/*
 * Laboration 1, uppgift 2: grafisk simulering av Lunar Lander,
 * samt extrauppgift X1: autopilot. Kräver lunarlander.jar i samma mapp.
 *
 *   javac -cp lunarlander.jar LunarLanderSimulatorG.java
 *   java -cp lunarlander.jar:. LunarLanderSimulatorG
 *   java -cp lunarlander.jar:. LunarLanderSimulatorG autopilot
 *
 *
 * Knappen har en text i taget, och texten bestämmer vad ett klick gör:
 * Start Simulation -> Start Engine -> Shut Down Engine -> Start Engine,
 * och Exit när skeppet landat eller kraschat.
 *
 */

import lunarLanderPackage.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class LunarLanderSimulatorG extends JFrame
        implements ActionListener, KeyListener, LunarLanderListener {

    // KNAPPENS TEXTER:
    private static final String KNAPP_STARTA_SIMULERING = "Start Simulation";
    private static final String KNAPP_STARTA_MOTOR      = "Start Engine";
    private static final String KNAPP_STANG_AV_MOTOR    = "Shut Down Engine";
    private static final String KNAPP_AVSLUTA           = "Exit";

    // SIMULERINGENS FYSIK: används av autopiloten, som räknar fram hur skeppet
    // skulle röra sig. Simuleringen tar ett steg per sekund, så värdena är per sekund.
    private static final double GRAVITATION       =  0.5;  // [m/s] så mycket minskar farten med motorn av
    private static final double MOTORKRAFT        =  1.0;  // [m/s] så mycket ökar farten av motorn
    private static final double MINSTA_SAKRA_FART = -2.0;  // [m/s] farten måste vara större än detta vid marken

    // Simuleringen flyttar skeppet en gång direkt efter varje händelse, och en gång
    // till innan nästa händelse hinner komma. Autopiloten måste därför räkna som om
    // den hade två sekunders fritt fall kvar när den bestämmer sig.
    private static final int SEKUNDER_INNAN_NASTA_BESLUT = 2;

    // FÄLT:
    // UML-diagrammet: fönstret har ett LunarLander-objekt, en JTextArea och en JButton.
    private final LunarLander skepp;
    private final JTextArea textruta;
    private final JButton knapp;

    private final boolean autopilotPa;          // sant om programmet startades med "autopilot"
    private boolean simuleringenPagar = false;  // motorn kan inte styras före eller efter simuleringen
    private boolean motornArPa = false;         // jar-filen berättar inte om motorn är på, så vi minns det själva

    // Inget av fälten behöver skyddas mot flera trådar: allt som ändrar dem körs av
    // den grafiska tråden. Se kommentaren i onShipUpdate.


    // MAIN: startar programmet
    public static void main(String[] args) {
        // Extrauppgift X1: autopiloten slås på med ett argument på kommandoraden.
        final boolean autopilot = args.length > 0 && args[0].equalsIgnoreCase("autopilot");

        // Swing-fönster ska skapas och visas av den grafiska tråden.
        SwingUtilities.invokeLater(() -> {
            LunarLanderSimulatorG fonster = new LunarLanderSimulatorG(autopilot);
            fonster.setVisible(true);
            fonster.requestFocus();   // så att piltangenterna hamnar hos fönstret
        });
    }

    // FÖNSTRET: bygger upp rutan, knappen och kopplingen till simuleringen
    public LunarLanderSimulatorG(boolean autopilotPa) {
        this.autopilotPa = autopilotPa;

        setTitle(autopilotPa ? "Lunar Lander - autopilot" : "Lunar Lander");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // programmet avslutas när fönstret stängs

        // Textrutan, där tillståndet skrivs ut varje sekund.
        textruta = new JTextArea(20, 78);   // 78 tecken breda rader, så att hela statusraden får plats
        textruta.setEditable(false);
        textruta.setFont(new Font("Monospaced", Font.PLAIN, 13));   // så att kolumnerna hamnar i linje
        textruta.setFocusable(false);
        add(new JScrollPane(textruta), BorderLayout.CENTER);

        // Den enda knappen. Dess text avgör vad ett klick betyder.
        knapp = new JButton(KNAPP_STARTA_SIMULERING);
        knapp.addActionListener(this);
        // En knapp tar normalt tangentbordsfokus, och då skulle den äta upp
        // piltangenterna innan fönstrets KeyListener får se dem. Genom att göra både
        // knappen och textrutan icke-fokuserbara blir fönstret självt det som lyssnar.
        knapp.setFocusable(false);
        add(knapp, BorderLayout.SOUTH);

        addKeyListener(this);   // Anropa om tangent trycks.

        pack();                               // Räknar ut fönstrets storlek
        setLocationRelativeTo(null);       // fönstret hamnar mitt på skärmen

        skepp = new LunarLander();
        skepp.setListener(this);           // registrera fönstret som lyssnare

        visa("Tryck på " + KNAPP_STARTA_SIMULERING + " för att börja.");
        visa("Landa mjukt: farten måste vara större än -2,0 m/s när höjden når 0.");
        visa("Styr med knappen, eller med piltangenterna upp och ned.");
    }

    // KNAPPEN: implementerar ActionListener
    public void actionPerformed(ActionEvent handelse) {
        String text = knapp.getText();     // knappens text bestämmer vad klicket ska göra

        if (KNAPP_STARTA_SIMULERING.equals(text)) {
            startaSimuleringen();
        } else if (KNAPP_STARTA_MOTOR.equals(text)) {
            startaMotorn();
        } else if (KNAPP_STANG_AV_MOTOR.equals(text)) {
            stangAvMotorn();
        } else if (KNAPP_AVSLUTA.equals(text)) {
            System.exit(0);
        }
    }

    // TANGENTBORDET: implementerar KeyListener
    public void keyReleased(KeyEvent handelse) {
        if (handelse.getKeyCode() == KeyEvent.VK_UP) {
            startaMotorn();
        } else if (handelse.getKeyCode() == KeyEvent.VK_DOWN) {
            stangAvMotorn();
        }
    }

    // KeyListener kräver tre metoder. Uppgiften vill att motorn styrs när tangenten
    // släpps, så dessa två är tomma. De måste ändå finnas: annars uppfyller klassen
    // inte interfacet, och då går koden inte att kompilera.
    public void keyPressed(KeyEvent handelse) { }

    public void keyTyped(KeyEvent handelse) { }

    // SIMULERINGEN: implementerar LunarLanderListener
    public void onShipUpdate(ShipEvent e) {
        // Simuleringen kör i en egen tråd, men Swing-komponenter får bara röras av den
        // grafiska tråden. invokeLater lämnar därför över
        // händelsen dit. Därmed körs all kod som ändrar fönstret och fälten av en och
        // samma tråd, och inget behöver skyddas mot trådkrockar.
        SwingUtilities.invokeLater(() -> hanteraHandelse(e));
    }

    // getState() avgör vilket av skeppets tre tillstånd som gäller. Jämförelsen görs
    // utan hänsyn till stora och små bokstäver.
    private void hanteraHandelse(ShipEvent e) {
        String tillstand = e.getState();

        visa(String.format("Höjd: %6.1f m   Fart: %6.1f m/s   Bränsle: %5.1f %%   Tillstånd: %s",
                e.getHeight(), e.getVelocity(), e.getFuel(), tillstand));

        if (tillstand.equalsIgnoreCase("hovering")) {
            // Utan bränsle brinner motorn inte.
            if (e.getFuel() <= 0 && motornArPa) {
                motornArPa = false;
                knapp.setText(KNAPP_STARTA_MOTOR);
            }
            if (autopilotPa) {
                styrMedAutopilot(e);
            }

        } else if (tillstand.equalsIgnoreCase("landed")) {
            visa(String.format("MJUK LANDNING! Skeppet landade med %.1f %% bränsle kvar.", e.getFuel()));
            avslutaSimuleringen();

        } else if (tillstand.equalsIgnoreCase("crashed")) {
            visa(String.format("KRASCH! Skeppet träffade marken med farten %.1f m/s.", e.getVelocity()));
            visa("Farten måste vara större än -2,0 m/s för en mjuk landning.");
            avslutaSimuleringen();
        }
    }

    // STYRNING AV MOTORN:
    // Knappen, piltangenterna och autopiloten går alla genom dessa metoder, så att
    // knappens text och motorläget alltid stämmer.

    private void startaSimuleringen() {
        simuleringenPagar = true;
        knapp.setText(KNAPP_STARTA_MOTOR);
        visa("");
        visa("Simuleringen startar. Motorn är avstängd, så skeppet tappar höjd direkt.");
        if (autopilotPa) {
            visa("Autopiloten är igång. Du kan styra själv samtidigt.");
        }
        skepp.run();                       // simuleringen får en egen tråd och skickar event varje sekund
    }

    private void avslutaSimuleringen() {
        simuleringenPagar = false;
        knapp.setText(KNAPP_AVSLUTA);
    }

    private void startaMotorn() {
        if (!simuleringenPagar) {
            return;
        }
        visa(skepp.startEngine());         // metoden svarar med hur försöket gick
        motornArPa = true;
        knapp.setText(KNAPP_STANG_AV_MOTOR);
    }

    private void stangAvMotorn() {
        if (!simuleringenPagar) {
            return;
        }
        visa(skepp.shutDownEngine());
        motornArPa = false;
        knapp.setText(KNAPP_STARTA_MOTOR);
    }

    // AUTOPILOTEN: extrauppgift X1
    /*
     * Autopiloten vilar på två regler:
     *
     *   1. Tänd motorn i sista stund. Först den sekund då ett fortsatt fritt fall
     *      skulle sluta i en krasch. Då brinner motorn så kort tid som möjligt,
     *      vilket är det som sparar bränsle.
     *   2. Stäng av motorn så snart den inte längre behövs, alltså när skeppet
     *      klarar landningen även utan motor, eller när det börjat stiga.
     *
     * Båda reglerna avgörs genom att räkna fram hur simuleringen skulle fortsätta,
     * med samma fysik som simulatorn själv använder.
     *
     * Varje start och avstängning kostar dessutom ett extra simuleringssteg, så
     * motorläget ändras bara när någon av reglerna verkligen slår till.
     *
     * Användaren kan styra samtidigt: ett klick eller ett tangenttryck gäller direkt,
     * och autopiloten tar ställning igen vid nästa händelse.
     */
    private void styrMedAutopilot(ShipEvent e) {
        double hojd = e.getHeight();
        double fart = e.getVelocity();

        if (!motornArPa) {
            // Kraschar om jag väntar? JA = Tänd motorn
            if (e.getFuel() > 0 && kraschar(hojd, fart, SEKUNDER_INNAN_NASTA_BESLUT)) {
                startaMotorn();
            }
        } else {
            // "Jag klarar mig utan motor" / "Jag åker uppåt" = Släck Motorn
            if (landarMjuktUtanMotor(hojd, fart) || fart >= 0) {
                stangAvMotorn();
            }
        }
    }

    /*
     * Svarar sant om skeppet skulle krascha ifall motorn tänds först efter ett antal
     * sekunders fortsatt fritt fall. Räkningen följer simuleringens egen fysik: höjden
     * ändras med den fart skeppet HADE, och farten ändras därefter.
     *
     * Att skeppet hinner stanna i luften räknas inte som en krasch - då tänds motorn
     * i god tid, och autopiloten behöver inte tända redan nu.
     */
    private static boolean kraschar(double hojd, double fart, int sekunderMedMotornAv) {
        for (int sekund = 0; sekund < sekunderMedMotornAv; sekund++) {
            // Fritt fall
            hojd += fart;
            fart -= GRAVITATION;
            if (hojd <= 0) {
                return fart <= MINSTA_SAKRA_FART;
            }
        }
        while (true) {
            // Motorn på
            hojd += fart;
            fart += MOTORKRAFT - GRAVITATION;
            if (hojd <= 0) {
                return fart <= MINSTA_SAKRA_FART;
            }
            if (fart >= 0) {
                return false;              // skeppet hinner stanna i luften
            }
        }
    }

    /*
     * Svarar sant om skeppet klarar en mjuk landning även med motorn avstängd hela
     * vägen ner. Då är det bara slöseri att låta den brinna vidare.
     */
    private static boolean landarMjuktUtanMotor(double hojd, double fart) {
        while (true) {
            hojd += fart;
            fart -= GRAVITATION;
            if (hojd <= 0) {
                return fart > MINSTA_SAKRA_FART;
            }
        }
    }

    // UTSKRIFT HJÄLPMETOD: en rad i taget till textrutan
    private void visa(String rad) {
        // Jar-filens svarsmeddelanden har extra radbrytningar omkring sig, trim tar bort dem.
        textruta.append(rad.trim() + "\n");
        textruta.setCaretPosition(textruta.getDocument().getLength());   // rulla ner till sista raden
    }
}
