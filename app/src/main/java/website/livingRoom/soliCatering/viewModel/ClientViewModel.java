package website.livingRoom.soliCatering.viewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import website.livingRoom.soliCatering.model.entitys.Client;
import website.livingRoom.soliCatering.model.entitys.InformationLivraison;
import website.livingRoom.soliCatering.model.entitys.Menu;
import website.livingRoom.soliCatering.repository.ArticlePanierRepository;
import website.livingRoom.soliCatering.repository.MenuRepository;
import website.livingRoom.soliCatering.utile.DelaiLivraison;
import website.livingRoom.soliCatering.utile.FormulaireEtat;

public class ClientViewModel extends AndroidViewModel {
    //FIELD
    private Client client;
    private InformationLivraison informationLivraison;
    private final MenuRepository menuRepository;
    private final ArticlePanierRepository articlePanierRepository;

    //NOTICE (HOURS) OF THE CURRENT ORDER: MENU NOTICE OR DISHES PREPARATION TIME, THE LONGEST WINS
    private final MediatorLiveData<Integer> delaiHeures = new MediatorLiveData<>();
    private int delaiMenuHeures = 24;
    private int tempsPreparationJours = 0;
    private boolean delaiObserve = false;


    //CONSTRUCTOR
    public ClientViewModel(@NonNull Application application) {
        super(application);

        menuRepository = new MenuRepository(application);
        articlePanierRepository = new ArticlePanierRepository(application);
        //NEW ORDER FORM: FORGET THE VALIDATION RESULTS OF THE PREVIOUS ONE
        FormulaireEtat.resetEtatFormulaire();
        client = new Client();
        informationLivraison = new InformationLivraison();
    }

    //METHODE
    //tu get current menu to create panier (call from a background thread)
    public Menu getCurrentMenu(int pointMenu) {
        return menuRepository.getMenu(pointMenu);
    }

    /*START TO OBSERVE THE NOTICE OF THE CURRENT ORDER (MENU + DISHES OF THE BASKET)*/
    public LiveData<Integer> getDelaiHeures(int pointMenu, int idPanier) {
        if (!delaiObserve) {
            delaiObserve = true;
            delaiHeures.addSource(menuRepository.observeMenu(pointMenu), menu -> {
                if (menu != null) delaiMenuHeures = menu.getDelaiHeures();
                publierDelai();
            });
            delaiHeures.addSource(articlePanierRepository.observeTempsPreparationMax(idPanier), jours -> {
                tempsPreparationJours = jours == null ? 0 : jours;
                publierDelai();
            });
        }
        return delaiHeures;
    }

    private void publierDelai() {
        delaiHeures.setValue(DelaiLivraison.delaiHeures(delaiMenuHeures, tempsPreparationJours));
    }

    //PROPRIETY
    //to access make access for data binding
    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public InformationLivraison getInformationLivraison() {
        return informationLivraison;
    }

    public void setInformationLivraison(InformationLivraison informationLivraison) {
        this.informationLivraison = informationLivraison;
    }
}
