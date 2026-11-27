/*
 * Laboration 1, uppgift 1: textbaserad simulering av Lunar Lander.
 * Kräver lunarlander.jar i samma mapp.
 *
 *   javac -cp lunarlander.jar LunarLanderSimulator.java
 *   java -cp lunarlander.jar:. LunarLanderSimulator
 *
 *
 * Användaren styr motorn från terminalen, och skeppets tillstånd skrivs ut
 * varje sekund: P och Enter startar motorn, A och Enter stänger av den.
 * Programmet avslutas när skeppet landat eller kraschat.
 *
 */

import lunarLanderPackage.*;   // klasserna i lunarlander.jar
import java.util.Scanner;

public class LunarLanderSimulator implements LunarLanderListener {

    // FÄLT:
    // Skeppet som kommandona skickas till. Det måste vara ett fält, eftersom det
    // är metoden lasKommandon som anropar startEngine och shutDownEngine.
    private final LunarLander skepp;

    public LunarLanderSimulator(LunarLander skepp) {
        this.skepp = skepp;
    }

    // MAIN: kopplar ihop lyssnaren med simuleringen och startar den
    public static void main(String[] args) {
        System.out.println();
        System.out.println("=== Lunar Lander: landa mjukt på månen ===");
        System.out.println("Farten måste vara större än -2,0 m/s när höjden når 0, annars kraschar skeppet.");
        System.out.println("Motorn är avstängd från start, så skeppet börjar tappa höjd direkt.");
        System.out.println("Skriv P och Enter för att starta motorn, A och Enter för att stänga av den.");
        System.out.println();

        LunarLander skepp = new LunarLander();                              // 1. objekt av klassen i jar-filen
        LunarLanderSimulator simulator = new LunarLanderSimulator(skepp);   // 2. objekt av vår lyssnarklass
        skepp.setListener(simulator);                                       // 3. registrera lyssnaren
        skepp.run();                                                        // 4. starta simuleringen

        // run() returnerar direkt och låter simuleringen köra i en egen tråd. Utan
        // raden nedan skulle main ta slut, och då avslutas hela programmet.
        simulator.lasKommandon();
    }

    // LYSSNARMETODEN: simuleringen anropar den en gång per sekund
    // getState() avgör vilket av skeppets tre tillstånd som gäller. Jämförelsen
    // görs utan hänsyn till stora och små bokstäver.

    public void onShipUpdate(ShipEvent e) {
        String tillstand = e.getState();

        if (tillstand.equalsIgnoreCase("hovering")) {
            // Skeppet flyger. Visa läget så att användaren kan bestämma sig.
            System.out.printf("Höjd: %6.1f m   Fart: %6.1f m/s   Bränsle: %5.1f %%   Tillstånd: %s%n",
                    e.getHeight(), e.getVelocity(), e.getFuel(), tillstand);

        } else if (tillstand.equalsIgnoreCase("landed")) {
            System.out.printf("%nMJUK LANDNING! Skeppet landade med %.1f %% bränsle kvar.%n", e.getFuel());
            System.exit(0);

        } else if (tillstand.equalsIgnoreCase("crashed")) {
            System.out.printf("%nKRASCH! Skeppet träffade marken med farten %.1f m/s.%n", e.getVelocity());
            System.out.println("Farten måste vara större än -2,0 m/s för en mjuk landning.");
            System.exit(0);
        }
    }

    // ANVÄNDARENS STYRNING: läser kommandon från terminalen tills simuleringen är över
    // Observera att varje anrop till startEngine och shutDownEngine dessutom stegar
    // fram simuleringen ett extra steg. Ett onödigt kommando kostar därför en extra
    // sekund, och med motorn på även en extra procentenhet bränsle.
    private void lasKommandon() {
        Scanner inmatning = new Scanner(System.in);

        while (inmatning.hasNextLine()) {
            String kommando = inmatning.nextLine().trim();

            if (kommando.equalsIgnoreCase("P")) {
                System.out.println(skepp.startEngine());       // metoden svarar med hur försöket gick
            } else if (kommando.equalsIgnoreCase("A")) {
                System.out.println(skepp.shutDownEngine());
            } else if (!kommando.isEmpty()) {
                System.out.println("Skriv P för att starta motorn, eller A för att stänga av den.");
            }
        }
    }
}
