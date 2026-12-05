package website.livingRoom.soliCatering.model.room;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import website.livingRoom.soliCatering.model.entitys.ArticlePanier;
import website.livingRoom.soliCatering.model.entitys.Categorie;
import website.livingRoom.soliCatering.model.entitys.Client;
import website.livingRoom.soliCatering.model.entitys.Evenement;
import website.livingRoom.soliCatering.model.entitys.Menu;
import website.livingRoom.soliCatering.model.entitys.Panier;
import website.livingRoom.soliCatering.model.entitys.Plat;
import website.livingRoom.soliCatering.model.room.dao.ArticlePanierDAO;
import website.livingRoom.soliCatering.model.room.dao.CategorieDAO;
import website.livingRoom.soliCatering.model.room.dao.ClientDAO;
import website.livingRoom.soliCatering.model.room.dao.EvenementDAO;
import website.livingRoom.soliCatering.model.room.dao.MenuDAO;
import website.livingRoom.soliCatering.model.room.dao.PanierDAO;
import website.livingRoom.soliCatering.model.room.dao.PlatDAO;

@Database(entities = {Evenement.class, Menu.class, Categorie.class, Plat.class, ArticlePanier.class, Panier.class, Client.class},
        version = 2
        /*autoMigrations = {
                @AutoMigration(from = 1, to = 2)
        }*/
        )
public abstract class AppDatabase extends RoomDatabase {
    //FIELD
    /*DEFINED A SINGLETON, PREVENT MULTIPLE INSTANCES OF DATA BASE OPENED AT THE SAME TIME.*/
    private static volatile AppDatabase INSTANCE;
    /*FIXED THREAD POOL*/
    public static final int NUMBER_OF_THREADS = 4;
    /* EXECUTOR SERVICE TO RUN DATA BASE OPERATIONS ASYNCHRONOUSLY ON A BACKGROUND THREAD.
     ONE POOL FOR THE WHOLE LIFE OF THE APP: IT IS NEVER SHUT DOWN (THE FRAGMENTS USED TO SHUT IT DOWN
     IN onPause AND WAIT UP TO 5 S ON THE UI THREAD, AND A WRITE COULD BE REJECTED IN BETWEEN)*/
    private static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    //METHODE
    //EXPOSE dao WITH ABSTRACT METHODE
    public abstract EvenementDAO evenementDAO();
    public abstract MenuDAO menuDAO();
    public abstract CategorieDAO categorieDAO();
    public abstract PlatDAO platDAO();
    public abstract ArticlePanierDAO articlePanierDAO();
    public abstract PanierDAO panierDAO();
    public abstract ClientDAO clientDAO();
    public static AppDatabase getDatabase(final Context context) {
        //BUILD DATA BASE WEN IS IT NULL
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),AppDatabase.class, "RoomDB")
                            .addCallback(sRoomDatabaseCallback)
                            // PRE-POPULATE THE DATABASE ON FIRST LAUNCH WITH THE CATALOGUE SHIPPED IN THE ASSETS
                            // (events, menus, categories, dishes). WITHOUT IT THE DATABASE IS CREATED EMPTY
                            // AND THE APP SHOWS NO MENU AT ALL.
                            .createFromAsset("database/RoomDB.db")
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        //RETURN INSTANCE OF DATA BASE
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            // POPULATE  DATA BASE IN THE BACKGROUND WITH EXECUTOR SERVICE
            databaseWriteExecutor.execute(() -> {
            });
        }
    };

    /* VERSION 1 -> 2: NOTICE OF EACH MENU IN HOURS (IT WAS ONLY WRITTEN IN THE "info" TEXT).
     KEEPS THE BASKETS AND ORDERS OF AN EXISTING INSTALLATION*/
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE menus ADD COLUMN delaiHeures INTEGER NOT NULL DEFAULT 24");
            database.execSQL("UPDATE menus SET delaiHeures = CASE WHEN info LIKE '%72%' THEN 72 WHEN info LIKE '%48%' THEN 48 ELSE 24 END");
        }
    };

    public static ExecutorService getDatabaseWriteExecutor() {
        return databaseWriteExecutor;
    }
}
