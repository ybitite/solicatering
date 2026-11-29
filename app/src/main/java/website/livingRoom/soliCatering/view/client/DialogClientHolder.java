package website.livingRoom.soliCatering.view.client;



import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import website.livingRoom.soliCatering.R;
import website.livingRoom.soliCatering.databinding.ViewClientBinding;
import website.livingRoom.soliCatering.model.entitys.Client;
import website.livingRoom.soliCatering.model.entitys.InformationLivraison;
import website.livingRoom.soliCatering.model.entitys.Menu;
import website.livingRoom.soliCatering.model.entitys.Panier;
import website.livingRoom.soliCatering.model.room.AppDatabase;
import website.livingRoom.soliCatering.repository.ClientRepository;
import website.livingRoom.soliCatering.repository.PanierRepository;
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

    public DialogClientHolder(ViewClientBinding binding, ClientViewModel clientViewModel, ConteurViewModel conteurViewModel, ClientRepository clientRepository, PanierRepository panierRepository) {
        this.binding = binding;
        this.clientViewModel = clientViewModel;
        this.conteurViewModel = conteurViewModel;
        this.clientRepository = clientRepository;
        this.panierRepository = panierRepository;
    }

    public void bind() {

        Helper.fixWidth(binding.mockViewFormClient);

        binding.cardViewViewClient.setMinimumWidth(Helper.getResources().getDisplayMetrics().widthPixels);
        binding.buttonValider.setOnClickListener(v -> onValiderClick());
        binding.imageViewClose.setOnClickListener(v -> onAnnullerClick());
    }

    private void onAnnullerClick() {
        Helper.naviguer(R.id.action_dialogClient_to_navigation_panier);
    }

    //methode to link to onclick valider button listener

    private void onValiderClick(){
        /*CHECK IF ALL EXPRESSION ALL ACCEPTED*/
        if (clientViewModel.getClient().checkAllExpression()) {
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
                        binding.buttonValider.setEnabled(true);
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
