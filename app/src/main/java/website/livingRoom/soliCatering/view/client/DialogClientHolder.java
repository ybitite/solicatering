package website.livingRoom.soliCatering.view.client;



import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.lifecycle.LifecycleOwner;

import java.util.Calendar;
import java.util.Locale;

import website.livingRoom.soliCatering.R;
import website.livingRoom.soliCatering.databinding.ViewClientBinding;
import website.livingRoom.soliCatering.model.entitys.Client;
import website.livingRoom.soliCatering.model.entitys.InformationLivraison;
import website.livingRoom.soliCatering.model.entitys.Menu;
import website.livingRoom.soliCatering.model.entitys.Panier;
import website.livingRoom.soliCatering.model.room.AppDatabase;
import website.livingRoom.soliCatering.repository.ClientRepository;
import website.livingRoom.soliCatering.repository.PanierRepository;
import website.livingRoom.soliCatering.utile.DelaiLivraison;
import website.livingRoom.soliCatering.utile.Helper;
import website.livingRoom.soliCatering.viewModel.ClientViewModel;
import website.livingRoom.soliCatering.viewModel.ConteurViewModel;

public class DialogClientHolder {
    //HANDLER TO RUN THE NAVIGATION BACK ON THE UI THREAD
    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());


    private final ViewClientBinding binding;
    private final ClientViewModel clientViewModel;

    private final ConteurViewModel conteurViewModel;

    private ClientRepository clientRepository;

    private PanierRepository panierRepository;

    //NOTICE OF THE ORDER IN HOURS (UPDATED FROM THE DATABASE, 24 H UNTIL THEN)
    private int delaiHeures = 24;

    public DialogClientHolder(ViewClientBinding binding, ClientViewModel clientViewModel, ConteurViewModel conteurViewModel, ClientRepository clientRepository, PanierRepository panierRepository) {
        this.binding = binding;
        this.clientViewModel = clientViewModel;
        this.conteurViewModel = conteurViewModel;
        this.clientRepository = clientRepository;
        this.panierRepository = panierRepository;
    }

    public void bind(LifecycleOwner lifecycleOwner) {

        Helper.fixWidth(binding.mockViewFormClient);

        binding.cardViewViewClient.setMinimumWidth(Helper.getResources().getDisplayMetrics().widthPixels);
        binding.buttonValider.setOnClickListener(v -> onValiderClick());
        binding.imageViewClose.setOnClickListener(v -> onAnnullerClick());

        //DATE AND TIME ARE CHOSEN WITH THE SYSTEM PICKERS (NO TYPING MISTAKE, NO DATE BEFORE THE NOTICE)
        binding.editTextDate.setOnClickListener(v -> choisirDate());
        binding.editTextTime.setOnClickListener(v -> choisirHeure());

        //CONTACT AND ADDRESS OF THE PREVIOUS ORDER
        clientViewModel.getDernierClient().observe(lifecycleOwner, clientViewModel::preRemplirContact);
        clientViewModel.getDerniereCommande().observe(lifecycleOwner, clientViewModel::preRemplirAdresse);

        //NOTICE OF THIS ORDER: SHOW THE FIRST POSSIBLE DELIVERY IN THE DATE FIELD
        clientViewModel.getDelaiHeures(conteurViewModel.getConteur().getPointDepart(), conteurViewModel.getConteur().getPanierActuel())
                .observe(lifecycleOwner, heures -> {
                    delaiHeures = heures;
                    Calendar premiere = DelaiLivraison.premiereLivraison(Calendar.getInstance(), delaiHeures);
                    binding.editTextDate.setHint(Helper.getResources().getString(R.string.hint_date_livraison_des,
                            DelaiLivraison.formatDate(premiere)));
                });
    }

    private void choisirDate() {
        Calendar maintenant = Calendar.getInstance();
        Calendar premiere = DelaiLivraison.premiereLivraison(maintenant, delaiHeures);
        //OPEN ON THE DATE ALREADY CHOSEN IF IT IS STILL POSSIBLE, OTHERWISE ON THE FIRST POSSIBLE DAY
        Calendar saisie = DelaiLivraison.lire(clientViewModel.getInformationLivraison().getDateLivr(), "23:59", maintenant);
        Calendar initiale = saisie != null && !saisie.before(premiere) ? saisie : premiere;
        DatePickerDialog dialog = new DatePickerDialog(binding.getRoot().getContext(),
                (picker, annee, mois, jour) -> {
                    Calendar choisie = (Calendar) maintenant.clone();
                    choisie.set(annee, mois, jour);
                    binding.editTextDate.setText(DelaiLivraison.formatDate(choisie));
                },
                initiale.get(Calendar.YEAR), initiale.get(Calendar.MONTH), initiale.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(DelaiLivraison.debutDuJour(premiere));
        dialog.show();
    }

    private void choisirHeure() {
        Calendar premiere = DelaiLivraison.premiereLivraison(Calendar.getInstance(), delaiHeures);
        new TimePickerDialog(binding.getRoot().getContext(),
                (picker, heure, minute) -> binding.editTextTime.setText(String.format(Locale.ROOT, "%02d:%02d", heure, minute)),
                premiere.get(Calendar.HOUR_OF_DAY), premiere.get(Calendar.MINUTE), true).show();
    }

    /*TRUE WHEN THE DELIVERY DATE AND TIME RESPECT THE NOTICE, OTHERWISE SHOW THE FIRST POSSIBLE ONE*/
    private boolean verifierDelai() {
        InformationLivraison info = clientViewModel.getInformationLivraison();
        Calendar maintenant = Calendar.getInstance();
        if (DelaiLivraison.respecte(DelaiLivraison.lire(info.getDateLivr(), info.getHeurLivr(), maintenant), maintenant, delaiHeures)) {
            return true;
        }
        Calendar premiere = DelaiLivraison.premiereLivraison(maintenant, delaiHeures);
        clientViewModel.getClient().afficherErreur(Helper.getResources().getString(R.string.erreur_delai,
                DelaiLivraison.formatDate(premiere), DelaiLivraison.formatHeure(premiere)));
        return false;
    }

    private void onAnnullerClick() {
        Helper.naviguer(R.id.action_dialogClient_to_navigation_panier);
    }

    //methode to link to onclick valider button listener

    private void onValiderClick(){
        /*CHECK IF ALL EXPRESSION ALL ACCEPTED*/
        if (clientViewModel.getClient().checkAllExpression() && verifierDelai()) {
            //AVOID A SECOND ORDER WITH A DOUBLE TAP WHILE THE FIRST ONE IS SAVED
            binding.buttonValider.setEnabled(false);

        /* SAVE CLIENT AND PANIER ON A WORKER THREAD, THEN COME BACK TO THE UI THREAD.
          THE PREVIOUS VERSION BLOCKED THE UI THREAD UP TO 30 S WITH awaitTermination (ANR RISK)
          AND RESET THE CONTEUR EVEN WHEN THE INSERT HAD FAILED (ORDER LOST SILENTLY)**/
            AppDatabase.getDatabaseWriteExecutor().execute(() -> {
                boolean saved = run();
                MAIN_THREAD.post(() -> {
                    if (saved) {
                        //create default conteur
                        conteurViewModel.resetConteur();
                        Helper.naviguer(R.id.action_global_navigation_historique);
                    } else {
                        //SAVE FAILED: KEEP THE BASKET AND TELL THE USER
                        binding.buttonValider.setEnabled(true);
                        Toast.makeText(binding.getRoot().getContext(), R.string.erreur_enregistrement, Toast.LENGTH_LONG).show();
                    }
                });
            });
        }
    }

    private boolean run() {
        try {
            Client client = clientViewModel.getClient();

            //Insert client or update it in Data Base
            clientRepository.insertClient(client);

            Menu menu = clientViewModel.getCurrentMenu(conteurViewModel.getConteur().getPointDepart());
            InformationLivraison informationLivraison = clientViewModel.getInformationLivraison();

            //create panier object
            Panier panier = new Panier(conteurViewModel.getConteur().getPanierActuel(), client.getIdClient(), client.getNomPrenom(),
                    1, menu.getId(), menu.getPrix(),
                    menu.getNomPic(), informationLivraison);

            //insert panier in date base
            panierRepository.insertPanier(panier);
            return true;
        }
        catch (Exception exception){
            Log.e("DialogClientHolder", "add client failed", exception);
            return false;
        }

    }

    @Override
    protected void finalize() throws Throwable {
        clientRepository = null;
        panierRepository = null;
        super.finalize( );
    }
}
