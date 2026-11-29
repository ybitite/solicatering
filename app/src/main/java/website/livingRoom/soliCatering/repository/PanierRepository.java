package website.livingRoom.soliCatering.repository;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.List;

import website.livingRoom.soliCatering.model.entitys.Panier;
import website.livingRoom.soliCatering.model.entitys.PanierWithAarticlePanierAndPlat;
import website.livingRoom.soliCatering.model.room.AppDatabase;
import website.livingRoom.soliCatering.model.room.dao.PanierDAO;

public class PanierRepository {
    //FIELD
    private final PanierDAO panierDAO;
    private final AppDatabase db;
    private final LiveData<List<PanierWithAarticlePanierAndPlat>> listPanierWithAarticlePanier;

    //CONSTRUCTOR
    public PanierRepository(Context context) {
        //GET DATA BASE
        db = AppDatabase.getDatabase(context);
        //GET LIVE DATA LIST PANIER FROM dao
        panierDAO = db.panierDAO();
        listPanierWithAarticlePanier = panierDAO.getPanierWithArticlePanierAndPlats();
    }

    //METHODE

    //insert new panier in data base (the call of methode is not on main thread)
    public void insertPanier(Panier panier) {
        panierDAO.insert(panier);
    }

    //LAST ORDER, FOR THE PRE-FILLING OF THE DELIVERY FORM
    public LiveData<Panier> observeDerniereCommande() {
        return panierDAO.observeDerniereCommande();
    }

    //CANCEL AN ORDER: ITS LINES AND THE ORDER ITSELF, IN ONE TRANSACTION, ON THE DATABASE EXECUTOR
    public void annulerCommande(int idPanier) {
        AppDatabase.getDatabaseWriteExecutor().execute(() -> {
            try {
                db.runInTransaction(() -> {
                    db.articlePanierDAO().deleteArticlePanier(idPanier);
                    panierDAO.deletePanier(idPanier);
                });
            } catch (Exception exception) {
                Log.e("PanierRepository", "cancel order failed", exception);
            }
        });
    }

    //return observable livedata of panier with article panier.
    public LiveData<List<PanierWithAarticlePanierAndPlat>> getPanierWithArticlePanierAndPlats() {
        return listPanierWithAarticlePanier;
    }



}
