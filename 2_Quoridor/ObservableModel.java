/*
 * Projekt 2, Quoridor med MVC, extrauppgift X2: en modell som meddelar sina observatörer.
 *
 * Ärver allt från QuoridorModel och lägger till en lista med observatörer.
 * Efter varje drag meddelas alla registrerade observatörer.
 */

import java.util.ArrayList;

public class ObservableModel extends QuoridorModel implements MyObservable {

    // FÄLT:
    // Observatörerna som ska meddelas när modellen ändras
    private ArrayList<MyObserver> observers = new ArrayList<>();

    // METODER SOM MyObservable KRÄVER:
    @Override
    public void addObserver(MyObserver o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(MyObserver o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        for (MyObserver o : observers) {
            o.update();
        }
    }

    // DRAGEN: görs som i QuoridorModel, sedan meddelas observatörerna.
    // Även ett ogiltigt drag ändrar modellens data, eftersom meddelandet ändras.
    @Override
    public boolean movePlayer(int row, int col) {
        boolean ok = super.movePlayer(row, col);
        notifyObservers();
        return ok;
    }

    @Override
    public boolean placeWall(int row, int col, boolean vertical) {
        boolean ok = super.placeWall(row, col, vertical);
        notifyObservers();
        return ok;
    }
}
