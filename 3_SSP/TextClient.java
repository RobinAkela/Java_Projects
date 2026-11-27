import java.io.*;
import java.net.*;
import java.util.Scanner;

// Enkel textklient: skickar namn, sedan en rad per drag. Tom rad kopplar ner.
public class TextClient {
    public static void main(String[] args) {
        // Samma val av address som i RPS, annars localhost
        String host = args.length > 0 ? args[0] : "localhost"; 
        try (Socket socket = new Socket(host, 4713);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter ut = new PrintWriter(socket.getOutputStream());
             Scanner tangentbord = new Scanner(System.in)) {
            ut.println("Charlotta");
            ut.flush(); // Skickas till server
            System.out.println(in.readLine()); // Skriver ut serverns svar.

            System.out.println("Skriv ett drag (tom rad avslutar):");
            while (true) { // Loop som väntar på en tom rad
                String rad = tangentbord.nextLine();
                ut.println(rad);
                ut.flush(); // Skickar raden till servern
                System.out.println("Servern: " + in.readLine()); // på tom rad svarar servern "Bye <namn>"
                if (rad.isEmpty()) break;
            }
        // Om servern inte är igång eller förbindelsen bryts
        } catch (IOException e) { 
            System.err.println("Kunde inte prata med servern: " + e.getMessage());
        }
    }
}

