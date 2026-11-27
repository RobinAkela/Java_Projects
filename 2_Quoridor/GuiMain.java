/*
 * Projekt 2, Quoridor med MVC, uppgift 2: startar den grafiska versionen av spelet.
 * Alla .java-filer i projektet måste ligga i samma mapp.
 *
 *   javac GuiMain.java
 *   java GuiMain
 *
 * Spelarna väljer "Move", "Horizontal wall" eller "Vertical wall" överst i fönstret
 * och klickar sedan på en ruta. Spelet slutar när en spelare har nått motsatta
 * sidan av brädet.
 */
public class GuiMain {

    // Skapar modellen och det grafiska gränssnittet och startar spelet.
    // GuiView är både vy och controller, så den behöver bara modellen.
    public static void main(String[] args) {
        ModelInterface model = new QuoridorModel();
        ControllerInterface gui = new GuiView(model);
        gui.start();
    }
}
