/*
 * Projekt 2, Quoridor med MVC, extrauppgift X2: interfacet för det som kan observeras.
 *
 * En klass som implementerar MyObservable håller en lista med observatörer
 * och meddelar alla i listan när något har ändrats.
 */
public interface MyObservable {

    // Lägger till en observatör i listan.
    void addObserver(MyObserver o);

    // Tar bort en observatör från listan.
    void removeObserver(MyObserver o);

    // Meddelar alla observatörer i listan att något har ändrats.
    void notifyObservers();
}
