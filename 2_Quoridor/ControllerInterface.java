/*
 * Project 2, Quoridor with MVC: the interface of the Controller.
 *
 * A controller receives the players' commands, passes them on to the model and
 * then asks the view to draw again. TextController implements it by reading
 * commands from the keyboard. In task 2 the GUI implements it as well, with
 * clicks on buttons instead of typed commands.
 *
 * Rows and columns are numbered 0-8, as in ModelInterface.
 */
public interface ControllerInterface {

    // Starts the game: shows the board and begins to take commands.
    void start();

    // Handles a player's request to move to (row, col).
    void move(int row, int col);

    // Handles a player's request to place a wall at (row, col).
    // The wall's position is described in ModelInterface.placeWall.
    void wall(int row, int col, boolean vertical);
}
