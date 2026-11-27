/*
 * Projekt 2, Quoridor med MVC, extrauppgift X2: interfacet för en observatör.
 *
 * En observatör får sin update() anropad när det den observerar har ändrats.
 */
public interface MyObserver {

    // Anropas när det som observeras har ändrats.
    void update();
}
