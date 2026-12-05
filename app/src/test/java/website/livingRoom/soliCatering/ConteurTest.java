package website.livingRoom.soliCatering;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import website.livingRoom.soliCatering.model.entitys.Conteur;

/**
 * Points counter rules: a basket is complete when all the points of the menu are used.
 */
public class ConteurTest {

    private static Conteur menuDe(int points) {
        return new Conteur("Menu", points, points, 0, 1);
    }

    @Test
    public void newMenu_notFullAndEveryDishAffordableUpToTheBudget() {
        Conteur conteur = menuDe(20);
        assertFalse(conteur.isPanierFull());
        assertTrue(conteur.isEnoughRestePoint(20));
        assertFalse(conteur.isEnoughRestePoint(21));
    }

    @Test
    public void basketIsFullOnlyWhenAllPointsAreUsed() {
        Conteur conteur = menuDe(20);
        conteur.upDatePointReste(-7);
        conteur.upDatePointReste(-7);
        assertEquals(6, conteur.getPointReste());
        assertFalse(conteur.isPanierFull());
        conteur.upDatePointReste(-6);
        assertTrue(conteur.isPanierFull());
    }

    @Test
    public void removingADishGivesThePointsBack() {
        Conteur conteur = menuDe(5);
        conteur.upDatePointReste(-5);
        conteur.upDatePointReste(3);
        assertEquals(3, conteur.getPointReste());
        assertFalse(conteur.isPanierFull());
    }

    @Test
    public void withoutMenuTheBasketIsNeverFull() {
        Conteur conteur = menuDe(0);
        assertFalse(conteur.isPanierFull());
    }

    @Test
    public void sameMenuAndCategoryChecks() {
        Conteur conteur = menuDe(15);
        assertTrue(conteur.isSemMenu(15));
        assertFalse(conteur.isSemMenu(20));
        conteur.setCategorieActuel(7);
        //WITH 6 POINTS LEFT, A 7-POINT CATEGORY IS NO LONGER POSSIBLE: GO BACK TO THE CATEGORIES
        assertTrue(conteur.isSemCategoriePossible(6));
        assertFalse(conteur.isSemCategoriePossible(7));
    }

    @Test
    public void eachOrderGetsANewBasketNumber() {
        Conteur conteur = menuDe(10);
        int avant = conteur.getPanierActuel();
        conteur.updatePanierActuel();
        assertEquals(avant + 1, conteur.getPanierActuel());
    }
}
