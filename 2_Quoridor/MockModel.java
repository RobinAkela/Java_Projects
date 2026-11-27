/*
 * Project 2, Quoridor with MVC: a mock (stand-in) for the model.
 *
 * Used while QuoridorModel is not finished, so that TextView and TextController
 * can be written and tried anyway. It has the same methods as the real model but
 * follows no rules: it always shows the same board, answers every move with true
 * and prints which method was called.
 *
 * Use it by creating it instead of the real model:
 *     ModelInterface model = new MockModel();
 */
public class MockModel implements ModelInterface {

    // FIELDS:
    // A fixed board with both players on their start squares and two walls,
    // so that a view has something to draw.
    private BoardState board;

    public MockModel() {
        board = BoardState.initial(9, 10);
        board = QuoridorEngine.applyWall(board, 1, 0, 3, false);  // horizontal, below row 0, columns 3-4
        board = QuoridorEngine.applyWall(board, 2, 3, 2, true);   // vertical, right of column 2, rows 3-4
    }

    // METHODS FROM ModelInterface:
    @Override
    public boolean movePlayer(int row, int col) {
        System.out.printf("MockModel: movePlayer(%d, %d) called%n", row, col);
        return true;
    }

    @Override
    public boolean placeWall(int row, int col, boolean vertical) {
        System.out.printf("MockModel: placeWall(%d, %d, %b) called%n", row, col, vertical);
        return true;
    }

    @Override
    public boolean hasWinner() {
        return false;   // nobody ever wins against the mock; stop the program with Ctrl+C
    }

    @Override
    public BoardState getBoard() {
        return board;
    }

    @Override
    public int getCurrentPlayer() {
        return 1;
    }

    @Override
    public String getMessage() {
        return "Mock model: player 1's turn";
    }
}
