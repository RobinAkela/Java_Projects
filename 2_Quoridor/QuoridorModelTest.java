/*
 * Projekt 2, Quoridor med MVC, uppgift 1: JUnit-tester för modellen.
 *
 * Testar QuoridorModels metoder movePlayer, placeWall och hasWinner med både
 * giltiga och ogiltiga drag. Reglerna kontrolleras av QuoridorEngine, så testerna
 * visar också att modellen och motorn fungerar tillsammans.
 *
 * Rader och kolumner räknas 0-8, som i ModelInterface.
 * Spelare 1 startar på (0,4) och spelare 2 på (8,4). Spelare 1 börjar.
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class QuoridorModelTest {

    private QuoridorModel model;

    // Körs före varje test, så att varje test börjar med ett nytt spel
    @BeforeEach
    public void setUp() {
        model = new QuoridorModel();
    }

    // Spelar fram tills spelarna står mitt emot varandra i kolumn 4:
    // spelare 1 på (4,4) och spelare 2 på (5,4). Sedan är det spelare 2:s tur.
    private void playUntilFacingEachOther() {
        model.movePlayer(1, 4);   // spelare 1
        model.movePlayer(7, 4);   // spelare 2
        model.movePlayer(2, 4);   // spelare 1
        model.movePlayer(6, 4);   // spelare 2
        model.movePlayer(3, 4);   // spelare 1
        model.movePlayer(5, 4);   // spelare 2
        model.movePlayer(4, 4);   // spelare 1
    }

    // MOVEPLAYER, GILTIGA DRAG:

    @Test
    public void validMoveOneStep() {
        assertTrue(model.movePlayer(1, 4));
        assertEquals(1, model.getBoard().p1r);
        assertEquals(4, model.getBoard().p1c);
        assertEquals(2, model.getCurrentPlayer());   // turen går över
    }

    @Test
    public void validJumpOverOpponent() {
        playUntilFacingEachOther();
        assertTrue(model.movePlayer(3, 4));   // spelare 2 hoppar över spelare 1
        assertEquals(3, model.getBoard().p2r);
        assertEquals(4, model.getBoard().p2c);
    }

    @Test
    public void validDiagonalWhenWallBehindOpponent() {
        playUntilFacingEachOther();
        model.placeWall(3, 4, false);   // spelare 2: vägg bakom spelare 1
        model.placeWall(0, 0, false);   // spelare 1: vägg långt bort
        assertFalse(model.movePlayer(3, 4));   // spelare 2 kan inte hoppa rakt över
        assertTrue(model.movePlayer(4, 3));    // men får gå snett åt sidan
    }

    // MOVEPLAYER, OGILTIGA DRAG:

    @Test
    public void invalidMoveTwoSteps() {
        assertFalse(model.movePlayer(2, 4));
        assertEquals(0, model.getBoard().p1r);       // pjäsen står kvar
        assertEquals(1, model.getCurrentPlayer());   // turen går inte över
    }

    @Test
    public void invalidMoveDiagonalWithoutReason() {
        assertFalse(model.movePlayer(1, 5));
    }

    @Test
    public void invalidMoveOutsideBoard() {
        assertFalse(model.movePlayer(-1, 4));
    }

    @Test
    public void invalidMoveThroughWall() {
        model.placeWall(0, 3, false);          // spelare 1: vägg under (0,3) och (0,4)
        model.movePlayer(7, 4);                // spelare 2
        assertFalse(model.movePlayer(1, 4));   // spelare 1 kan inte gå genom väggen
    }

    // PLACEWALL, GILTIGA DRAG:

    @Test
    public void validWall() {
        assertTrue(model.placeWall(3, 3, false));
        assertTrue(model.getBoard().hWalls[3][3]);   // väggen är två rutor lång
        assertTrue(model.getBoard().hWalls[3][4]);
        assertEquals(9, model.getBoard().p1WallsLeft);   // väggen förbrukas
        assertEquals(2, model.getCurrentPlayer());       // turen går över
    }

    // PLACEWALL, OGILTIGA DRAG:

    @Test
    public void invalidHalfWallAtEdge() {
        // I sista kolumnen finns bara plats för en halv vägg
        assertFalse(model.placeWall(3, 8, false));
        assertEquals(10, model.getBoard().p1WallsLeft);   // ingen vägg förbrukas
        assertEquals(1, model.getCurrentPlayer());        // turen går inte över
    }

    @Test
    public void invalidWallThatEnclosesAPlayer() {
        // Fyra väggar under rad 0 över kolumn 0-7 ...
        model.placeWall(0, 0, false);   // spelare 1
        model.placeWall(0, 2, false);   // spelare 2
        model.placeWall(0, 4, false);   // spelare 1
        model.placeWall(0, 6, false);   // spelare 2
        // ... och en lodrät vägg till höger om kolumn 7 skulle stänga in spelare 1
        assertFalse(model.placeWall(0, 7, true));
    }

    @Test
    public void invalidWallWhenNoWallsLeft() {
        // 20 väggar, 10 per spelare. Kolumn 4 hålls öppen så att ingen stängs in.
        for (int row = 1; row <= 5; row++) {
            model.placeWall(row, 0, false);
            model.placeWall(row, 2, false);
            model.placeWall(row, 5, false);
            model.placeWall(row, 7, false);
        }
        assertEquals(0, model.getBoard().p1WallsLeft);
        assertEquals(0, model.getBoard().p2WallsLeft);
        assertFalse(model.placeWall(7, 0, false));   // spelare 1 har inga väggar kvar
    }

    // HASWINNER:

    @Test
    public void noWinnerAtStart() {
        assertFalse(model.hasWinner());
    }

    @Test
    public void winnerWhenPlayerReachesOppositeSide() {
        // Spelare 1 går rakt ner i kolumn 4, spelare 2 flyttar fram och tillbaka på sista raden
        model.movePlayer(1, 4);   // spelare 1
        model.movePlayer(8, 3);   // spelare 2
        model.movePlayer(2, 4);
        model.movePlayer(8, 4);
        model.movePlayer(3, 4);
        model.movePlayer(8, 3);
        model.movePlayer(4, 4);
        model.movePlayer(8, 4);
        model.movePlayer(5, 4);
        model.movePlayer(8, 3);
        model.movePlayer(6, 4);
        model.movePlayer(8, 4);
        model.movePlayer(7, 4);
        model.movePlayer(8, 3);
        assertFalse(model.hasWinner());
        model.movePlayer(8, 4);   // spelare 1 når sista raden
        assertTrue(model.hasWinner());
        assertFalse(model.movePlayer(0, 4));   // inga drag efter att någon vunnit
    }
}
