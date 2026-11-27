import java.util.Scanner;

/**
 * Hanterar användarens textkommandon enligt MVC.
 * Modellen sköter spelregler och turbyte. Vyn sköter presentationen.
 * Spelaren skriver rader och kolumner 1–9. De räknas om till 0–8,
 * som gruppens interface använder.
 */
public class TextController implements ControllerInterface {
    private ModelInterface model;
    private ViewInterface view;
    private Scanner input;

    public TextController(ModelInterface model, ViewInterface view) {
        this.model = model;
        this.view = view;
        input = new Scanner(System.in);
    }

    @Override
    public void start() {
        view.refresh();
        showHelp();

        if (model.hasWinner()) {
            view.showMessage("Spelet är slut – en spelare har vunnit.");
            return;
        }

        boolean running = true;
        while (running && !model.hasWinner() && input.hasNextLine()) {
            // En separat Scanner läser orden i en enda kommandorad.
            Scanner commandInput = new Scanner(input.nextLine());
            running = handleCommand(commandInput);
            commandInput.close();
        }
        // input stängs inte här eftersom det också skulle stänga System.in.
    }

    // Returnerar false vid quit, annars true så att inmatningen fortsätter.
    private boolean handleCommand(Scanner commandInput) {
        if (!commandInput.hasNext()) {
            return true;
        }
        String command = commandInput.next();

        if (command.equalsIgnoreCase("quit")) {
            if (commandInput.hasNext()) {
                view.showMessage("Skriv bara: quit");
                return true;
            }
            view.showMessage("Programmet avslutas.");
            return false;
        } else if (command.equalsIgnoreCase("help")) {
            if (commandInput.hasNext()) {
                view.showMessage("Skriv bara: help");
            } else {
                showHelp();
            }
        } else if (command.equalsIgnoreCase("move") || command.equalsIgnoreCase("wall")) {
            readAction(command, commandInput);
        } else {
            view.showMessage("Okänt kommando. Skriv help för hjälp.");
        }
        return true;
    }

    private void readAction(String command, Scanner commandInput) {
        // Kontrollera inmatningen innan vi läser heltalen.
        if (!commandInput.hasNextInt()) {
            view.showMessage("Ange rad och kolumn som heltal. Skriv help för exempel.");
            return;
        }
        int row = commandInput.nextInt();
        if (!commandInput.hasNextInt()) {
            view.showMessage("Ange rad och kolumn som heltal. Skriv help för exempel.");
            return;
        }
        int col = commandInput.nextInt();

        // Spelaren skriver 1–9, men modellen räknar 0–8
        row = row - 1;
        col = col - 1;

        if (command.equalsIgnoreCase("move")) {
            if (commandInput.hasNext()) {
                view.showMessage("Skriv: move rad kolumn. Exempel: move 1 4");
                return;
            }
            move(row, col);
        } else {
            if (!commandInput.hasNext()) {
                view.showMessage("Skriv: wall rad kolumn h/v. Exempel: wall 2 3 h");
                return;
            }
            String direction = commandInput.next();
            if (!direction.equalsIgnoreCase("h") && !direction.equalsIgnoreCase("v")) {
                view.showMessage("Ange h för horisontell eller v för vertikal vägg.");
                return;
            }
            if (commandInput.hasNext()) {
                view.showMessage("Skriv: wall rad kolumn h/v. Exempel: wall 2 3 h");
                return;
            }
            wall(row, col, direction.equalsIgnoreCase("v"));
        }
    }

    @Override
    public void move(int row, int col) {
        if (model.hasWinner()) {
            view.showMessage("Spelet är redan slut.");
            return;
        }
        boolean success = model.movePlayer(row, col);
        showResult(success, "Flytten kunde inte genomföras.");
    }

    @Override
    public void wall(int row, int col, boolean vertical) {
        if (model.hasWinner()) {
            view.showMessage("Spelet är redan slut.");
            return;
        }
        boolean success = model.placeWall(row, col, vertical);
        showResult(success, "Väggen kunde inte placeras.");
    }

    private void showResult(boolean success, String errorMessage) {
        // Vyn läser brädet och modellens status när den uppdateras.
        view.refresh();
        if (!success) {
            view.showMessage(errorMessage);
        }
        if (model.hasWinner()) {
            view.showMessage("Spelet är slut – en spelare har vunnit.");
        }
    }

    private void showHelp() {
        view.showMessage("Kommandon: move rad kolumn | wall rad kolumn h/v | help | quit. "
                + "Rutor anges med 1–9, väggankare med 1–8. "
                + "Exempel: move 1 4 eller wall 2 3 h.");
    }
}
