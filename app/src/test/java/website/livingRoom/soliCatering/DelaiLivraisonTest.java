package website.livingRoom.soliCatering;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;
import java.util.TimeZone;

import website.livingRoom.soliCatering.utile.DelaiLivraison;

/**
 * Delivery notice rule: menu notice vs dishes preparation time, rounding, strict parsing.
 */
public class DelaiLivraisonTest {

    private static Calendar moment(int annee, int mois, int jour, int heure, int minute) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("Europe/Zurich"));
        calendar.clear();
        calendar.set(annee, mois - 1, jour, heure, minute, 0);
        return calendar;
    }

    @Test
    public void delai_longestOfMenuNoticeAndPreparationTime() {
        assertEquals(72, DelaiLivraison.delaiHeures(72, 1));
        assertEquals(48, DelaiLivraison.delaiHeures(24, 2));
        assertEquals(24, DelaiLivraison.delaiHeures(24, 0));
        assertEquals(0, DelaiLivraison.delaiHeures(-5, -1));
    }

    @Test
    public void premiereLivraison_addsNoticeAndRoundsToNextQuarter() {
        Calendar maintenant = moment(2026, 11, 30, 10, 7);
        Calendar premiere = DelaiLivraison.premiereLivraison(maintenant, 24);
        assertEquals("01/12/2026", DelaiLivraison.formatDate(premiere));
        assertEquals("10:15", DelaiLivraison.formatHeure(premiere));
        //THE INPUT IS NOT MODIFIED
        assertEquals(7, maintenant.get(Calendar.MINUTE));
    }

    @Test
    public void premiereLivraison_exactQuarterStaysAndSecondsRoundUp() {
        assertEquals("10:30", DelaiLivraison.formatHeure(DelaiLivraison.premiereLivraison(moment(2026, 11, 30, 10, 30), 0)));
        Calendar avecSecondes = moment(2026, 11, 30, 10, 30);
        avecSecondes.set(Calendar.SECOND, 20);
        assertEquals("10:45", DelaiLivraison.formatHeure(DelaiLivraison.premiereLivraison(avecSecondes, 0)));
    }

    @Test
    public void premiereLivraison_crossesMonthAndYear() {
        Calendar premiere = DelaiLivraison.premiereLivraison(moment(2026, 12, 30, 20, 0), 72);
        assertEquals("02/01/2027", DelaiLivraison.formatDate(premiere));
    }

    @Test
    public void lire_acceptsFormFormats() {
        Calendar fuseau = moment(2026, 11, 30, 0, 0);
        Calendar lu = DelaiLivraison.lire("3/12/2026", "9:30", fuseau);
        assertNotNull(lu);
        assertEquals("03/12/2026", DelaiLivraison.formatDate(lu));
        assertEquals("09:30", DelaiLivraison.formatHeure(lu));
    }

    @Test
    public void lire_refusesImpossibleOrMissingValues() {
        Calendar fuseau = moment(2026, 11, 30, 0, 0);
        assertNull(DelaiLivraison.lire("31/02/2027", "12:00", fuseau));
        assertNull(DelaiLivraison.lire("12/12/2026", "25:00", fuseau));
        assertNull(DelaiLivraison.lire("2026-12-12", "12:00", fuseau));
        assertNull(DelaiLivraison.lire(null, "12:00", fuseau));
        assertNull(DelaiLivraison.lire("12/12/2026", null, fuseau));
    }

    @Test
    public void respecte_boundaries() {
        Calendar maintenant = moment(2026, 11, 30, 10, 0);
        assertTrue(DelaiLivraison.respecte(moment(2026, 12, 3, 10, 0), maintenant, 72));
        assertFalse(DelaiLivraison.respecte(moment(2026, 12, 3, 9, 45), maintenant, 72));
        assertFalse(DelaiLivraison.respecte(moment(2026, 11, 29, 12, 0), maintenant, 24));
        assertFalse(DelaiLivraison.respecte(null, maintenant, 24));
    }
}
