package website.livingRoom.soliCatering;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.Cursor;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import website.livingRoom.soliCatering.model.entitys.Menu;
import website.livingRoom.soliCatering.model.room.AppDatabase;

/**
 * The bundled database (assets/database/RoomDB.db) opens with the current schema
 * (Room checks the identity hash) and contains the demo catalogue.
 */
@RunWith(AndroidJUnit4.class)
public class CatalogueEmbarqueTest {

    private static final String NOM_BASE = "catalogue-test.db";
    private Context context;
    private AppDatabase db;

    @Before
    public void ouvrir() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(NOM_BASE);
        db = Room.databaseBuilder(context, AppDatabase.class, NOM_BASE)
                .createFromAsset("database/RoomDB.db")
                .allowMainThreadQueries()
                .build();
    }

    @After
    public void fermer() {
        db.close();
        context.deleteDatabase(NOM_BASE);
    }

    private int compter(String table) {
        try (Cursor cursor = db.query("SELECT COUNT(*) FROM " + table, null)) {
            cursor.moveToFirst();
            return cursor.getInt(0);
        }
    }

    @Test
    public void catalogueIsComplete() {
        assertEquals(2, compter("evenements"));
        assertEquals(4, compter("menus"));
        assertEquals(4, compter("categories"));
        assertEquals(24, compter("plats"));
        //NO CUSTOMER DATA IS SHIPPED WITH THE APP
        assertEquals(0, compter("clients"));
        assertEquals(0, compter("paniers"));
        assertEquals(0, compter("articlepaniers"));
    }

    @Test
    public void everyCategoryHasDishesAndEveryMenuANotice() {
        try (Cursor cursor = db.query("SELECT c.point, COUNT(p.id) FROM categories c LEFT JOIN plats p ON p.point = c.point GROUP BY c.point", null)) {
            while (cursor.moveToNext()) {
                assertTrue("category " + cursor.getInt(0) + " has no dish", cursor.getInt(1) > 0);
            }
        }
        Menu royal = db.menuDAO().getMenus(20);
        assertNotNull(royal);
        assertEquals(72, royal.getDelaiHeures());
        assertEquals(24, db.menuDAO().getMenus(5).getDelaiHeures());
    }

    @Test
    public void noLoremIpsumAndValidVegetarianFlags() {
        assertEquals(0, compter("plats WHERE discription LIKE '%Lorem%' OR vegui NOT IN ('o', 'n')"));
        assertEquals(0, compter("evenements WHERE discription LIKE '%Lorem%'"));
    }
}
