/*
 * Projekt 2, Quoridor med MVC.
 * 
 * Skriver ut brädet i terminalen: Pjäserna, väggarna, hur många väggar
 * varje spelare har kvar och modellens meddelande.
 * Vyn känner bara till modellen, och bara genom ModelInterface.
 * Därför fungerar den både med QuoridorModel och
 * med MockModel
 */

public class TextView implements ViewInterface {
    // Deklarera fältet
    private ModelInterface model;

    // Konstruktorn sparar modellen
    public TextView(ModelInterface model) {
        this.model = model;
    }
    
    // Metoderna som ViewInterface kräver
    @Override
    public void refresh() {
        BoardState board = model.getBoard();

        // Kolumnnummer överst
        System.out.print("    ");
        for (int col = 0; col < board.size; col++) {
            System.out.print((col + 1) + "   ");
        }
        System.out.println();

        // En rad i taget: radnummer och rutor
        for (int row = 0; row < board.size; row++) {
            System.out.printf("%2d  ", row + 1);
            // Går igenom varje ruta i raden. Totalt 81 varv.
            for (int col = 0; col < board.size; col++) {
                // Läser vad som står i rutan.
                // Tom = 0, 1/2 beroende på spelare.
                int cell = board.cells[row][col];
                // Skriver punkt om cellen är tom
                if (cell == 0) {
                    System.out.print(".");
                } else {
                    System.out.print(cell);
                }
                // Lodrät vägg till höger om rutan?
                if (col < board.size - 1 && board.vWalls[row][col]) {
                    System.out.print(" | ");
                } else {
                    System.out.print("   ");
                }
            }
            System.out.println();

            // Linje under raden med vågräta väggar (inte under sista raden)
            if (row < board.size - 1) {
                System.out.print("   ");
                for (int col = 0; col < board.size; col++) {
                    if (board.hWalls[row][col]) {
                        System.out.print("--- ");
                    } else {
                        System.out.print("    ");
                    }
                }
                System.out.println();
            }
        }

        // Väggar kvar och meddelandet från modellen
        System.out.println();
        System.out.printf("Walls left: player 1: %d, player 2: %d%n", board.p1WallsLeft, board.p2WallsLeft);
        System.out.println(model.getMessage());
    }

    // Skriver ut ett meddelande som inte kommer från modellen,
    // t.ex "Unknown Command"
    @Override
    public void showMessage(String text) {
        System.out.println(text);
    }
}