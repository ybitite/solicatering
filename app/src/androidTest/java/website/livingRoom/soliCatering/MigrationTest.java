package website.livingRoom.soliCatering;

import static org.junit.Assert.assertEquals;

import android.database.Cursor;

import androidx.room.testing.MigrationTestHelper;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

import website.livingRoom.soliCatering.model.room.AppDatabase;

/**
 * Migration 1 -> 2 (menus.delaiHeures) keeps the data of an existing installation
 * and gives each menu the notice written in its "info" text.
 */
@RunWith(AndroidJUnit4.class)
public class MigrationTest {

    private static final String NOM_BASE = "migration-test";

    @SuppressWarnings("deprecation")
    @Rule
    public MigrationTestHelper helper = new MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            AppDatabase.class.getCanonicalName(),
            new FrameworkSQLiteOpenHelperFactory());

    @Test
    public void migrate1To2_keepsOrdersAndSetsTheNotice() throws IOException {
        try (SupportSQLiteDatabase v1 = helper.createDatabase(NOM_BASE, 1)) {
            v1.execSQL("INSERT INTO menus (id, nom, discription, idPic, nomPic, point, prix, info) VALUES "
                    + "(1, 'Menu Royal', '', 0, '', 20, 30, '*Le menu doit etre commander 72h à l''avance'), "
                    + "(4, 'Menu Petite Faim', '', 0, '', 5, 15, '*Le menu doit etre commander 24h à l''avance')");
            v1.execSQL("INSERT INTO paniers (id, nom, discription, idPic, nomPic, idClientOwner, nomPrenom, idMenu, prix, etat, "
                    + "dateLivr, heurLivr, remarque, nombre, rue, numeroRue, codePostal, ville) VALUES "
                    + "(7, '', '', 0, '', 0, 'MULLER Anna', 1, 30, 1, '03/12/2026', '12:00', '', 40, 'Effingerstrasse', 10, 3008, 'Bern')");
        }

        SupportSQLiteDatabase v2 = helper.runMigrationsAndValidate(NOM_BASE, 2, true, AppDatabase.MIGRATION_1_2);

        try (Cursor menus = v2.query("SELECT id, delaiHeures FROM menus ORDER BY id")) {
            menus.moveToFirst();
            assertEquals(72, menus.getInt(1));
            menus.moveToNext();
            assertEquals(24, menus.getInt(1));
        }
        try (Cursor panier = v2.query("SELECT nomPrenom, nombre FROM paniers WHERE id = 7")) {
            panier.moveToFirst();
            assertEquals("MULLER Anna", panier.getString(0));
            assertEquals(40, panier.getInt(1));
        }
    }
}
