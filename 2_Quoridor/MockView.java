/*
 * Projekt 2
 * Används medan TextView inte är klar, så att TextController ändå kan skrivas
 * och provköras. Den ritar ingenting, den skriver bara ut vilken metod som anropades.
 *
 * Använd den genom att skapa den i stället för den riktiga vyn:
 *     ViewInterface view = new MockView();
 */
public class MockView implements ViewInterface {

    @Override
    public void refresh() {
        System.out.println("MockView: refresh() called");
    }

    @Override
    public void showMessage(String text) {
        System.out.println("MockView: showMessage(\"" + text + "\") called");
    }
}
