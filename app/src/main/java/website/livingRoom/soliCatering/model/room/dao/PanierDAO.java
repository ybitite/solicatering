package website.livingRoom.soliCatering.model.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

import website.livingRoom.soliCatering.model.entitys.Panier;
import website.livingRoom.soliCatering.model.entitys.PanierWithAarticlePanierAndPlat;

@Dao
public interface PanierDAO {

    //inser new panier in paniers
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(Panier panier);

    //select all panier from paniers with article panier and plat
    @Transaction
    @Query("SELECT * FROM paniers ORDER BY etat ASC")
    LiveData<List<PanierWithAarticlePanierAndPlat>> getPanierWithArticlePanierAndPlats();

    //LAST ORDER (TO PRE-FILL THE DELIVERY ADDRESS OF THE NEXT ONE)
    @Query("SELECT * FROM paniers ORDER BY id DESC LIMIT 1")
    LiveData<Panier> observeDerniereCommande();

    //DELETE CURENT  PANIER
    @Query("DELETE FROM paniers WHERE id LIKE :idPanier")
    void deletePanier(int idPanier);

}
