package website.livingRoom.soliCatering;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import website.livingRoom.soliCatering.model.entitys.Adresse;
import website.livingRoom.soliCatering.model.entitys.ArticlePanier;
import website.livingRoom.soliCatering.model.entitys.ArticlePanierAndPlat;
import website.livingRoom.soliCatering.model.entitys.InformationLivraison;
import website.livingRoom.soliCatering.model.entitys.Panier;
import website.livingRoom.soliCatering.model.entitys.PanierWithAarticlePanierAndPlat;
import website.livingRoom.soliCatering.model.entitys.Plat;
import website.livingRoom.soliCatering.model.room.AppDatabase;

/**
 * Basket and order queries on an in-memory database: quantities, preparation time,
 * order with its dishes, cancellation.
 */
@RunWith(AndroidJUnit4.class)
public class PanierDaoTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private AppDatabase db;

    @Before
    public void creer() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class).allowMainThreadQueries().build();
        db.platDAO().insert(new Plat(1, "Tajine aux pruneaux", "", 0, "", 7, 2, 1, 30f, "tajine", "n"));
        db.platDAO().insert(new Plat(2, "Zaalouk", "", 0, "", 2, 3, 2, 10f, "salade", "o"));
    }

    @After
    public void fermer() {
        db.close();
    }

    //WAIT FOR THE FIRST VALUE OF A LIVEDATA
    private static <T> T valeur(LiveData<T> liveData) throws InterruptedException {
        Object[] resultat = new Object[1];
        CountDownLatch latch = new CountDownLatch(1);
        Observer<T> observer = new Observer<T>() {
            @Override
            public void onChanged(T t) {
                resultat[0] = t;
                latch.countDown();
                liveData.removeObserver(this);
            }
        };
        liveData.observeForever(observer);
        assertTrue("no value", latch.await(5, TimeUnit.SECONDS));
        @SuppressWarnings("unchecked") T t = (T) resultat[0];
        return t;
    }

    @Test
    public void quantityUpdateAndLongestPreparationTime() throws InterruptedException {
        assertNull(valeur(db.articlePanierDAO().observeTempsPreparationMax(1)));
        db.articlePanierDAO().insert(new ArticlePanier(1, 1, 1));
        db.articlePanierDAO().insert(new ArticlePanier(1, 2, 1));
        db.articlePanierDAO().updateNombreArticlePanier(1, 1, 2);

        List<ArticlePanierAndPlat> articles = valeur(db.articlePanierDAO().getArticlePanierWithPlats(1));
        assertEquals(2, articles.size());
        for (ArticlePanierAndPlat article : articles) {
            if (article.plat.getId() == 1) assertEquals(3, article.articlePanier.getNombrePlat());
        }
        assertEquals(Integer.valueOf(2), valeur(db.articlePanierDAO().observeTempsPreparationMax(1)));
    }

    @Test
    public void orderWithItsDishesThenCancellation() throws InterruptedException {
        db.articlePanierDAO().insert(new ArticlePanier(5, 1, 2));
        InformationLivraison livraison = new InformationLivraison("03/12/2026", "12:00", "", (short) 40,
                new Adresse("Effingerstrasse", 10, 3008, "Bern"));
        db.panierDAO().insert(new Panier(5, 0, "MULLER Anna", 1, 1, 30f, "", livraison));

        List<PanierWithAarticlePanierAndPlat> commandes = valeur(db.panierDAO().getPanierWithArticlePanierAndPlats());
        assertEquals(1, commandes.size());
        assertEquals("Tajine aux pruneaux", commandes.get(0).listArticlePanierAndPlat.get(0).plat.getNom());
        assertEquals(40, commandes.get(0).panier.getInformationLivraison().getNombre());
        assertEquals("Bern", valeur(db.panierDAO().observeDerniereCommande()).getInformationLivraison().getAdresse().getVille());

        //SAME STATEMENTS AS PanierRepository.annulerCommande
        db.runInTransaction(() -> {
            db.articlePanierDAO().deleteArticlePanier(5);
            db.panierDAO().deletePanier(5);
        });
        assertTrue(valeur(db.panierDAO().getPanierWithArticlePanierAndPlats()).isEmpty());
        assertTrue(valeur(db.articlePanierDAO().getArticlePanierWithPlats(5)).isEmpty());
    }
}
