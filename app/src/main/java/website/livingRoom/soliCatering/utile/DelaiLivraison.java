package website.livingRoom.soliCatering.utile;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * DELIVERY DELAY RULE (PURE JAVA, TESTED ON THE JVM).
 * A CATERING CAN BE DELIVERED AT THE EARLIEST AFTER THE LONGEST OF:
 * - THE NOTICE OF THE MENU (menus.delaiHeures, 24 TO 72 H),
 * - THE PREPARATION TIME OF THE SLOWEST DISH OF THE BASKET (plats.tempsEnJour, IN DAYS).
 * java.util.Calendar IS USED ON PURPOSE: java.time WOULD NEED CORE LIBRARY DESUGARING ON minSdk 21.
 */
public final class DelaiLivraison {

    //SAME FORMATS AS THE FORM: DD/MM/YYYY AND HH:MM
    private static final String FORMAT_DATE = "dd/MM/yyyy";
    private static final String FORMAT_HEURE = "HH:mm";

    private DelaiLivraison() {
    }

    /*NOTICE IN HOURS: THE MENU NOTICE OR THE DISHES PREPARATION TIME, THE LONGEST WINS*/
    public static int delaiHeures(int delaiMenuHeures, int tempsPreparationJours) {
        return Math.max(Math.max(delaiMenuHeures, 0), Math.max(tempsPreparationJours, 0) * 24);
    }

    /*FIRST POSSIBLE DELIVERY, ROUNDED UP TO THE NEXT QUARTER OF AN HOUR*/
    public static Calendar premiereLivraison(Calendar maintenant, int delaiHeures) {
        Calendar premiere = (Calendar) maintenant.clone();
        premiere.add(Calendar.HOUR_OF_DAY, delaiHeures);
        boolean arrondir = premiere.get(Calendar.SECOND) > 0 || premiere.get(Calendar.MILLISECOND) > 0;
        premiere.set(Calendar.SECOND, 0);
        premiere.set(Calendar.MILLISECOND, 0);
        int minute = premiere.get(Calendar.MINUTE);
        int reste = minute % 15;
        if (reste != 0 || arrondir) premiere.add(Calendar.MINUTE, 15 - reste);
        return premiere;
    }

    /*PARSE THE DATE AND TIME TYPED IN THE FORM (STRICT), NULL IF ONE OF THEM IS NOT VALID*/
    public static Calendar lire(String date, String heure, Calendar fuseau) {
        if (date == null || heure == null) return null;
        SimpleDateFormat format = new SimpleDateFormat("d/M/yyyy H:mm", Locale.ROOT);
        format.setLenient(false);
        format.setTimeZone(fuseau.getTimeZone());
        try {
            Calendar resultat = (Calendar) fuseau.clone();
            resultat.setTime(format.parse(date.trim() + " " + heure.trim()));
            return resultat;
        } catch (ParseException e) {
            return null;
        }
    }

    /*TRUE WHEN THE REQUESTED DELIVERY RESPECTS THE NOTICE*/
    public static boolean respecte(Calendar livraison, Calendar maintenant, int delaiHeures) {
        return livraison != null && !livraison.before(premiereLivraison(maintenant, delaiHeures));
    }

    public static String formatDate(Calendar calendar) {
        return format(calendar, FORMAT_DATE);
    }

    public static String formatHeure(Calendar calendar) {
        return format(calendar, FORMAT_HEURE);
    }

    /*START OF THE DAY OF THE GIVEN MOMENT, IN MILLISECONDS (MINIMUM OF THE DATE PICKER)*/
    public static long debutDuJour(Calendar calendar) {
        Calendar jour = (Calendar) calendar.clone();
        jour.set(Calendar.HOUR_OF_DAY, 0);
        jour.set(Calendar.MINUTE, 0);
        jour.set(Calendar.SECOND, 0);
        jour.set(Calendar.MILLISECOND, 0);
        return jour.getTimeInMillis();
    }

    private static String format(Calendar calendar, String motif) {
        SimpleDateFormat format = new SimpleDateFormat(motif, Locale.ROOT);
        format.setTimeZone(calendar.getTimeZone());
        return format.format(calendar.getTime());
    }
}
