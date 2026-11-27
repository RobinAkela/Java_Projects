/*
 * Projekt 2, Quoridor med MVC, extrauppgift X2: textvyn som observatör.
 *
 * Ärver allt från TextView och implementerar MyObserver.
 * När modellen meddelar att den har ändrats skrivs brädet ut i terminalen.
 */
public class MyTextView extends TextView implements MyObserver {

    // KONSTRUKTOR: TextView sparar modellen
    public MyTextView(ModelInterface model) {
        super(model);
    }

    // METOD SOM MyObserver KRÄVER:
    // Anropas av modellen när den har ändrats
    @Override
    public void update() {
        refresh();
    }
}
