package website.livingRoom.soliCatering;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import website.livingRoom.soliCatering.utile.ExpressionValidateur;

/**
 * Unit tests of the order form validation rules (pure Java, run on the host JVM).
 */
public class ExpressionValidateurTest {

    @Test
    public void nom_acceptsAccentsApostropheAndHyphen() {
        assertTrue(ExpressionValidateur.validNom("Müller"));
        assertTrue(ExpressionValidateur.validNom("D'Alembert"));
        assertTrue(ExpressionValidateur.validNom("Jean-Pierre"));
    }

    @Test
    public void nom_refusesEmptyTooLongOrSymbols() {
        assertFalse(ExpressionValidateur.validNom(""));
        assertFalse(ExpressionValidateur.validNom("a".repeat(36)));
        assertFalse(ExpressionValidateur.validNom("<script>"));
    }

    @Test
    public void ville_acceptsSwissCompoundNames() {
        assertTrue(ExpressionValidateur.validVille("Bern"));
        assertTrue(ExpressionValidateur.validVille("La Chaux-de-Fonds"));
        assertTrue(ExpressionValidateur.validVille("St. Gallen"));
    }

    @Test
    public void codePostal_isFourDigits() {
        assertTrue(ExpressionValidateur.validCodePostal("3011"));
        assertFalse(ExpressionValidateur.validCodePostal("301"));
        assertFalse(ExpressionValidateur.validCodePostal("30110"));
        assertFalse(ExpressionValidateur.validCodePostal("30a1"));
    }

    @Test
    public void numeroRue_isOneToSixDigits() {
        assertTrue(ExpressionValidateur.validNumRue("12"));
        assertFalse(ExpressionValidateur.validNumRue(""));
        assertFalse(ExpressionValidateur.validNumRue("12b"));
    }

    @Test
    public void email_basicCases() {
        assertTrue(ExpressionValidateur.validEmail("exemple@gmail.com"));
        assertTrue(ExpressionValidateur.validEmail("prenom.nom@livingroom.ch"));
        assertFalse(ExpressionValidateur.validEmail("exemple.gmail.com"));
        assertFalse(ExpressionValidateur.validEmail("exemple@"));
    }

    @Test
    public void phone_swissAndInternationalFormats() {
        assertTrue(ExpressionValidateur.validPhone("079 123 45 67"));
        assertTrue(ExpressionValidateur.validPhone("0791234567"));
        assertTrue(ExpressionValidateur.validPhone("+41 79 123 45 67"));
        assertFalse(ExpressionValidateur.validPhone("12345"));
    }

    @Test
    public void dateAndHeure_formats() {
        assertTrue(ExpressionValidateur.validDate("24/12/2023"));
        assertTrue(ExpressionValidateur.validDate("1/6/2023"));
        assertFalse(ExpressionValidateur.validDate("32/01/2023"));
        assertFalse(ExpressionValidateur.validDate("2023-12-24"));
        assertTrue(ExpressionValidateur.validHeure("18:30"));
        assertFalse(ExpressionValidateur.validHeure("24:00"));
    }

    @Test
    public void remarque_isOptionalFreeTextUpTo500Characters() {
        assertTrue(ExpressionValidateur.validRemarque(null));
        assertTrue(ExpressionValidateur.validRemarque(""));
        assertTrue(ExpressionValidateur.validRemarque("Sans gluten, merci ! Livraison avant 18h."));
        assertTrue(ExpressionValidateur.validRemarque("a".repeat(500)));
        assertFalse(ExpressionValidateur.validRemarque("a".repeat(501)));
    }

    @Test
    public void nombre_isBetween30And999Persons() {
        assertTrue(ExpressionValidateur.validNombre("30"));
        assertTrue(ExpressionValidateur.validNombre("999"));
        assertFalse(ExpressionValidateur.validNombre("29"));
        assertFalse(ExpressionValidateur.validNombre("1000"));
        assertFalse(ExpressionValidateur.validNombre("abc"));
    }
}
