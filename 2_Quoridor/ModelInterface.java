/*
 * Project 2, Quoridor with MVC: the interface of the Model.
 *
 * Lists the methods that the View and the Controller may call on the model.
 * QuoridorModel (the real model) and MockModel (a stand-in used while the real
 * model is being written) both implement it, so the View and the Controller
 * work with either one.
 *
 * Rows and columns are numbered 0-8, as in QuoridorEngine. Row 0 is the top row,
 * where player 1 starts. Player 2 starts on row 8.
 */
public interface ModelInterface {

    // Moves the player whose turn it is to (row, col).
    // Returns true if the move was allowed and made, false otherwise.
    boolean movePlayer(int row, int col);

    // Places a wall for the player whose turn it is. A wall is two squares long:
    //   horizontal: below row `row`, covering columns col and col+1
    //   vertical:   to the right of column `col`, covering rows row and row+1
    // Returns true if the wall was allowed and placed, false otherwise.
    boolean placeWall(int row, int col, boolean vertical);

    // Returns true when a player has reached the opposite side of the board.
    boolean hasWinner();

    // Returns the current board, so that a view can draw pieces, walls and walls left.
    BoardState getBoard();

    // Returns whose turn it is: 1 or 2.
    int getCurrentPlayer();

    // Returns a status message for the players, e.g. "Player 2's turn" or "Invalid move".
    String getMessage();
}
