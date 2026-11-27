/*
 * Projekt 2, Quoridor med MVC, extrauppgift X2: det grafiska gränssnittet som observatör.
 *
 * Ärver allt från GuiView och implementerar MyObserver.
 * När modellen meddelar att den har ändrats ritas fönstret om.
 */
public class MyView extends GuiView implements MyObserver {

    // KONSTRUKTOR: GuiView bygger fönstret
    public MyView(ModelInterface model) {
        super(model);
    }

    // METOD SOM MyObserver KRÄVER:
    // Anropas av modellen när den har ändrats
    @Override
    public void update() {
        refresh();
    }
}
