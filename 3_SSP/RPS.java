import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.*;
import java.util.List;
import javax.swing.*;

// Huvudklass, utbyggd från RPSSkel: en uppkoppling mot Server4713 som behålls hela spelet.
class RPS extends JFrame {
    // Varje drag slår nästa i listan: STEN > SAX > PASE > STEN.
    private static final List<String> ORDER = List.of("STEN", "SAX", "PASE");
    // Index = (eget drag - motståndarens drag + 3) % 3, positioner i ORDER.
    private static final String[] OUTCOME = {"OAVGJORT", "FÖRLORADE", "VANN"};
    private static final String[] COUNT = {"ETT ...", "TVÅ ..."};
    // Instansvariabler
    private final Gameboard myboard, computersboard;
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private int counter; // 0, 1, 2 – på tredje trycket spelas draget

    // Kastar till main vid misslyckad uppkoppling
    RPS(String host, String name) throws IOException { 
        socket = new Socket(host, 4713);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream());
        send(name);
        setTitle(in.readLine()); // "Hello, <namn>"
        // Gör metoden play till en ActionListener
        myboard = new Gameboard(name, this::play);
        computersboard = new Gameboard("Datorn");
        // Lägger spelplan bredvid varandra i en panel med 1 rad, 2 kolumner
        JPanel boards = new JPanel(new GridLayout(1, 2)); 
        boards.add(myboard);
        boards.add(computersboard);
        // Avsluta knappen
        JButton closebutton = new JButton("Avsluta");
        closebutton.addActionListener(e -> quit());

        add(boards, BorderLayout.CENTER);
        add(closebutton, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(350, 650);
        setVisible(true);
    }

    // Lyssnare för spelknapparna.
    private void play(ActionEvent e) {
        if (counter < 2) {
            if (counter == 0) {
                myboard.resetColor();
                computersboard.resetColor();
            }
            myboard.setLower(COUNT[counter]);
            computersboard.setLower(COUNT[counter]);
            counter++;
            return;
        }
        counter = 0;
        String myMove = e.getActionCommand();
        String computerMove = askServer(myMove);
        showMove(myboard, myMove, computerMove);
        showMove(computersboard, computerMove, myMove);
    }

    // Visar draget och avgör vinnare
    private static void showMove(Gameboard board, String own, String other) {
        board.markPlayed(own); // Färgar knappen efter drag
        board.setUpper(own);   // Skriver draget ovanför knapparna
        String result = OUTCOME[(ORDER.indexOf(own) - ORDER.indexOf(other) + 3) % 3]; // Avgör vinnare
        board.setLower(result); // Skriver ut resultatet
        if (result.equals("VANN")) board.wins(); // Vid vinst, öka poäng
    }
    
    // Komminucera med servern under tiden
    private String askServer(String myMove) {
        try {
            send(myMove);
            // Läser Serverns svar
            String answer = in.readLine();
            if (answer == null) throw new IOException("servern stängde förbindelsen");
            if (!ORDER.contains(answer)) throw new IOException("oväntat svar: " + answer);
            return answer;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Fel mot servern: " + ex.getMessage());
            System.exit(1);
            return null;
        }
    }

    // Lyssnare för avsluta-knappen: tom sträng betyder nedkoppling.
    private void quit() {
        send("");
        try {
            socket.close();
        } catch (IOException ignored) {
            // vi avslutar ändå
        }
        System.exit(0);
    }
    
    // Hjälpmetod: Skriv rader till server och tömmer buffert
    private void send(String line) {
        out.println(line);
        out.flush();
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        String name = JOptionPane.showInputDialog("Ditt namn:");
        if (name == null || name.isBlank()) name = "Spelare";
        try {
            new RPS(host, name);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Kunde inte koppla upp mot " + host + ":4713\n" + e.getMessage());
            System.exit(1);
        }
    }
}
