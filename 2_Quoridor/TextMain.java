/*
 * Project 2, Quoridor with MVC, task 1: starts the text version of the game.
 * All .java files of the lab must be in the same folder.
 *
 *   javac TextMain.java
 *   java TextMain
 *
 * The players take turns typing commands: "move ROW COL" or "wall ROW COL h/v",
 * with rows and columns numbered 1-9. The game ends when a player has reached
 * the opposite side of the board.
 */
public class TextMain {

    // Creates the model, the view and the controller, connects them and starts the game.
    // To try TextView or TextController before QuoridorModel is finished,
    // write new MockModel() instead of new QuoridorModel().
    public static void main(String[] args) {
        ModelInterface model = new QuoridorModel();
        ViewInterface view = new TextView(model);
        ControllerInterface controller = new TextController(model, view);
        controller.start();
    }
}
