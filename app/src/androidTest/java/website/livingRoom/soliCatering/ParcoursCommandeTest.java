package website.livingRoom.soliCatering;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;
import android.os.SystemClock;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * End-to-end order on a fresh install: menu, categories, dishes, basket, delivery form,
 * order history, then cancellation. Texts come from the resources, so the test runs in
 * French, German or English.
 */
@RunWith(AndroidJUnit4.class)
public class ParcoursCommandeTest {

    private Context context;
    private ActivityScenario<MainActivity> scenario;

    @Before
    public void installationNeuve() {
        context = ApplicationProvider.getApplicationContext();
        //FRESH INSTALL: CATALOGUE COPIED AGAIN FROM THE ASSETS, EMPTY COUNTER
        context.deleteDatabase("RoomDB");
        context.getSharedPreferences(context.getString(R.string.conteur_file_name), Context.MODE_PRIVATE).edit().clear().commit();
        scenario = ActivityScenario.launch(MainActivity.class);
    }

    @After
    public void fermer() {
        scenario.close();
    }

    //THE DATABASE IS READ ON BACKGROUND THREADS: WAIT UNTIL THE VIEW IS THERE (MAX 20 S)
    private static void attendre(Matcher<View> matcher) {
        long fin = SystemClock.uptimeMillis() + 20_000;
        while (true) {
            try {
                onView(matcher).check(matches(isDisplayed()));
                return;
            } catch (Throwable erreur) {
                if (SystemClock.uptimeMillis() > fin) throw erreur;
                SystemClock.sleep(250);
            }
        }
    }

    //THE ITEMS USE DATA BINDING (TEXT SET ON THE NEXT FRAME): CLICK THE DISPLAYED TEXT, THE TOUCH GOES TO THE ITEM
    private static void cliquerElement(String texte) {
        attendre(withText(texte));
        onView(withText(texte)).perform(click());
    }

    private void ajouterPlat(String plat) {
        cliquerElement(plat);
        attendre(withId(R.id.buttonAjouterPanier));
        onView(withId(R.id.buttonAjouterPanier)).perform(click());
    }

    //CLICK A CHILD VIEW OF A LIST ITEM EVEN IF THE ITEM IS TALLER THAN THE SCREEN
    private static ViewAction cliquerEnfant(int id) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return ViewMatchers.isAssignableFrom(View.class);
            }

            @Override
            public String getDescription() {
                return "click child " + id;
            }

            @Override
            public void perform(UiController uiController, View view) {
                view.findViewById(id).performClick();
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    @Test
    public void orderFromMenuToHistoryThenCancel() {
        //HOME -> MENUS: "Menu Petite Faim" = 5 POINTS, 24 H NOTICE
        attendre(withText(R.string.button_commander));
        onView(withText(R.string.button_commander)).perform(click());
        attendre(withText("Menu Royal"));
        //MENUS ARE SORTED BY POINTS (20, 15, 10, 5): "Menu Petite Faim" IS THE 4TH, BELOW THE FOLD
        onView(withId(R.id.mRecycler)).perform(RecyclerViewActions.scrollToPosition(3));
        cliquerElement("Menu Petite Faim");

        //3 + 2 POINTS: A SALAD, THEN A SAUCE (THE APP GOES BACK TO THE CATEGORIES BY ITSELF)
        cliquerElement("Salades traditionnelles");
        ajouterPlat("Salade chlada");
        cliquerElement("Sauces mijotées");
        ajouterPlat("Zaalouk");

        //ALL POINTS USED: THE BASKET OPENS, THE ORDER CAN BE CONFIRMED
        attendre(withText(R.string.bt_valider_cmd));
        onView(withId(R.id.buttonValiderCmd)).perform(click());

        //DELIVERY FORM, IN 3 DAYS AT NOON (THE NOTICE IS 24 H)
        Calendar livraison = Calendar.getInstance();
        livraison.add(Calendar.DAY_OF_MONTH, 3);
        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).format(livraison.getTime());
        attendre(withId(R.id.editTextNom));
        onView(withId(R.id.editTextNom)).perform(replaceText("Muller"));
        onView(withId(R.id.editTextPrenom)).perform(replaceText("Anna"));
        onView(withId(R.id.editTextPhone)).perform(replaceText("079 123 45 67"));
        onView(withId(R.id.editTextEmail)).perform(replaceText("anna@example.ch"));
        onView(withId(R.id.editTextRue)).perform(replaceText("Effingerstrasse"));
        onView(withId(R.id.editTextNumRue)).perform(replaceText("10"));
        onView(withId(R.id.editTextCodePostal)).perform(replaceText("3008"));
        onView(withId(R.id.editTextVille)).perform(replaceText("Bern"));
        onView(withId(R.id.editTextDate)).perform(replaceText(date));
        onView(withId(R.id.editTextTime)).perform(replaceText("12:00"));
        onView(withId(R.id.editTextRemarque)).perform(replaceText("Sans gluten, merci."));
        onView(withId(R.id.editTextNombre)).perform(replaceText("30"));
        closeSoftKeyboard();
        onView(withId(R.id.buttonValider)).perform(click());

        //ORDER HISTORY: THE NEW ORDER IS THERE
        attendre(withText(context.getString(R.string.text_titre_catering) + " " + date));

        //CANCEL IT: THE EMPTY STATE COMES BACK
        onView(withId(R.id.panierRecycler)).perform(RecyclerViewActions.actionOnItemAtPosition(0, cliquerEnfant(R.id.buttonAnnulerCommande)));
        attendre(withText(R.string.bt_oui_annuler));
        onView(withText(R.string.bt_oui_annuler)).perform(click());
        attendre(withId(R.id.textViewHistoriqueVide));
    }
}
