/*
 * Projekt 2, Quoridor med MVC, uppgift 2: det grafiska gränssnittet.
 *
 * GuiView är både vy och controller. Som vy visar den brädet som 81 knappar,
 * och som controller tar den emot klick och skickar dem vidare till modellen.
 * Därför implementerar den både ViewInterface och ControllerInterface.
 * ActionListener är Swings eget interface för att få veta när en knapp klickas.
 */

import java.awt.*;         // layouter och färger
import java.awt.event.*;   // ActionListener och ActionEvent (klick)
import javax.swing.*;      // JFrame, JButton, JRadioButton, JLabel med flera

public class GuiView implements ViewInterface, ControllerInterface, ActionListener {

    // FÄLT:
    private ModelInterface model;                // modellen som allt läses från
    private JFrame frame;                        // fönstret
    private JButton[][] squares;                 // de 81 rutorna, squares[rad][kolumn]
    private JRadioButton moveChoice;             // valet "Move"
    private JRadioButton horizontalWallChoice;   // valet "Horizontal wall"
    private JRadioButton verticalWallChoice;     // valet "Vertical wall"
    private JLabel statusLabel;                  // textraden längst ner

    // KONSTRUKTOR: bygger fönstret
    public GuiView(ModelInterface model) {
        this.model = model;

        // Fönstret och de 81 knapparna
        frame = new JFrame("Quoridor");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Rutnätet: en panel med 9 rader och 9 kolumner
        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(9, 9));

        squares = new JButton[9][9];
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                JButton square = new JButton();
                square.setPreferredSize(new Dimension(60, 60));
                square.addActionListener(this);   // GuiView får veta när rutan klickas
                squares[row][col] = square;
                boardPanel.add(square);
            }
        }
        frame.add(boardPanel, BorderLayout.CENTER);

        // Textraden längst ner
        statusLabel = new JLabel(" ");
        frame.add(statusLabel, BorderLayout.SOUTH);

        // De tre valen överst
        moveChoice = new JRadioButton("Move");
        horizontalWallChoice = new JRadioButton("Horizontal wall");
        verticalWallChoice = new JRadioButton("Vertical wall");
        moveChoice.setSelected(true);   // "Move" är valt från början

        // En ButtonGroup gör att bara ett av valen kan vara markerat åt gången
        ButtonGroup choices = new ButtonGroup();
        choices.add(moveChoice);
        choices.add(horizontalWallChoice);
        choices.add(verticalWallChoice);

        // Valen läggs på en egen panel överst i fönstret
        JPanel choicePanel = new JPanel();
        choicePanel.add(moveChoice);
        choicePanel.add(horizontalWallChoice);
        choicePanel.add(verticalWallChoice);
        frame.add(choicePanel, BorderLayout.NORTH);

        // Gör fönstret lagom stort för allt innehåll (måste stå sist)
        frame.pack();
    }

    // METODER SOM ControllerInterface KRÄVER:

    // Ritar brädet och visar fönstret.
    @Override
    public void start() {
        refresh();
        frame.setVisible(true);
    }

    // En spelare vill flytta till (row, col): be modellen göra draget och rita om.
    @Override
    public void move(int row, int col) {
        model.movePlayer(row, col);
        refresh();
    }

    // En spelare vill sätta en vägg på (row, col): be modellen sätta väggen och rita om.
    @Override
    public void wall(int row, int col, boolean vertical) {
        model.placeWall(row, col, vertical);
        refresh();
    }

    // METODER SOM ViewInterface KRÄVER:

    // Uppdaterar knapparna och textraden utifrån modellen.
    @Override
    public void refresh() {
        BoardState board = model.getBoard();

        // Gå igenom alla 81 rutor
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                JButton square = squares[row][col];

                // Pjäsen på rutan
                int cell = board.cells[row][col];
                if (cell == 0) {
                    square.setText("");
                } else {
                    square.setText(String.valueOf(cell));
                }

                // Väggar som tjocka kanter under och till höger om rutan
                int bottom = 1;
                int right = 1;
                if (row < 8 && board.hWalls[row][col]) {
                    bottom = 6;
                }
                if (col < 8 && board.vWalls[row][col]) {
                    right = 6;
                }
                square.setBorder(BorderFactory.createMatteBorder(1, 1, bottom, right, Color.BLACK));
            }
        }

        // Meddelandet och väggar kvar i textraden längst ner
        String status = model.getMessage()
                + "     Walls left: player 1: " + board.p1WallsLeft
                + ", player 2: " + board.p2WallsLeft;
        statusLabel.setText(status);
    }

    // Visar ett meddelande i textraden längst ner.
    @Override
    public void showMessage(String text) {
        statusLabel.setText(text);
    }

    // METODER FÖR KLICK:

    // Anropas av Swing när någon av de 81 knapparna klickas.
    @Override
    public void actionPerformed(ActionEvent e) {
        // Leta upp vilken av de 81 knapparna som klickades
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (e.getSource() == squares[row][col]) {
                    squareClicked(row, col);
                }
            }
        }
    }

    // Avgör om ett klick på rutan (row, col) betyder flytt eller vägg.
    private void squareClicked(int row, int col) {
        if (moveChoice.isSelected()) {
            move(row, col);
        } else if (horizontalWallChoice.isSelected()) {
            wall(row, col, false);
        } else if (verticalWallChoice.isSelected()) {
            wall(row, col, true);
        }
    }
}