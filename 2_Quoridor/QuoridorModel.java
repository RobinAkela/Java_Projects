// Modellen för Quoridor. Håller spelets läge (bräde, tur, meddelande)
// och använder QuoridorEngine för att kolla reglerna.
// Känner inte till View eller Controller, de pratar med den via ModelInterface.
public class QuoridorModel implements ModelInterface {

    // Konstanter som aldrig ändras
    private static final int SIZE = 9;               // brädet är 9x9
    private static final int WALLS_PER_PLAYER = 10;  // väggar per spelare

    // Fälten är modellens minne. De är private så att bara modellen kan ändra dem.
    private BoardState board;      // aktuellt bräde, håller även antal väggar kvar
    private int currentPlayer;     // vems tur, 1 eller 2
    private String message;        // statusmeddelande till spelarna

    // Konstruktorn körs när ett nytt QuoridorModel skapas.
    // Ställer upp startläget: pjäserna på startrutorna och spelare 1 börjar.
    public QuoridorModel() {
        board = BoardState.initial(SIZE, WALLS_PER_PLAYER);
        currentPlayer = 1;
        message = "Player 1's turn";
    }

    // Flyttar aktuell spelare till (row, col). Anropas av controllern.
    // Returnerar true om draget gjordes, annars false.
    public boolean movePlayer(int row, int col) {
        // Inga drag efter att någon vunnit
        if (hasWinner()) {
            message = "The game is over";
            return false;
        }
        // Motorn avgör om draget följer reglerna
        if (!QuoridorEngine.isValidMove(board, currentPlayer, row, col)) {
            message = "Invalid move, player " + currentPlayer + " try again";
            return false;
        }
        // BoardState kan inte ändras, applyMove ger ett nytt bräde som måste sparas
        board = QuoridorEngine.applyMove(board, currentPlayer, row, col);
        // Vid vinst byts inte turen, currentPlayer är då vinnaren
        if (hasWinner()) {
            message = "Player " + currentPlayer + " wins!";
            return true;
        }
        switchPlayer();
        return true;
    }

    // Placerar en vägg för aktuell spelare. Anropas av controllern.
    // Horisontell vägg: under rad row, kolumn col och col+1.
    // Vertikal vägg: höger om kolumn col, rad row och row+1.
    public boolean placeWall(int row, int col, boolean vertical) {
        // Inga väggar efter att någon vunnit
        if (hasWinner()) {
            message = "The game is over";
            return false;
        }
        // applyWall kollar väggar kvar, placering och att ingen blir instängd.
        // Är väggen inte tillåten returneras samma bräde som skickades in.
        BoardState next = QuoridorEngine.applyWall(board, currentPlayer, row, col, vertical);
        // Samma objekt betyder att väggen nekades
        if (next == board) {
            message = "Wall not allowed, player " + currentPlayer + " try again";
            return false;
        }
        // Väggen godkändes, det nya brädet blir det aktuella
        board = next;
        switchPlayer();
        return true;
    }

    // Frågar motorn om någon har nått andra sidan
    public boolean hasWinner() {
        return QuoridorEngine.hasWinner(board);
    }

    // Getters: lämnar ut fälten så att vyn kan rita spelet
    public BoardState getBoard() {
        return board;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public String getMessage() {
        return message;
    }

    // Byter tur och uppdaterar meddelandet.
    // Används av både movePlayer och placeWall så koden inte upprepas.
    private void switchPlayer() {
        currentPlayer = (currentPlayer == 1) ? 2 : 1;   // 1 blir 2, 2 blir 1
        message = "Player " + currentPlayer + "'s turn";
    }
}
