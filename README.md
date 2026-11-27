# Java_Projects

Mindre och större Java-projekt, från matematisk modellering till spel, nätverk och designmönster.
Labbarna 1–6 kommer från kursen Programutvecklingsteknik på KTH.

| Projekt | Innehåll |
|---|---|
| [n_dimensional_linear_calc](n_dimensional_linear_calc) | Längden av en bruten linje genom punkter i ett n-dimensionellt rum |
| [Labb1_LunarLander](Labb1_LunarLander) | Simulering av en månlandare, i text och med grafiskt gränssnitt, plus en autopilot |
| [Labb2_Quoridor](Labb2_Quoridor) | Brädspelet Quoridor byggt med MVC och Observer, med grafisk vy och textvy samt JUnit-tester |
| [Labb3_SSP](Labb3_SSP) | Sten-sax-påse mot en server över TCP-sockets, med grafisk klient och textklient |
| [Labb4_Design](Labb4_Design) | Designmönster: Composite (en resväska) och inkapsling med paket (Human), skrivet som noweb-dokument |
| [Labb5_Yatzy](Labb5_Yatzy) | Poängräkning i Yatzy utvecklad med testdriven utveckling (TDD) |

## Köra labbarna

- **Labb1** kräver kursens `lunarlander.jar` i samma mapp (ingår inte här). Kommandona står överst i källfilerna.
- **Labb2** och **Labb5** använder JUnit 5. Ladda ner
  [`junit-platform-console-standalone-1.14.4.jar`](https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.14.4/)
  och lägg den i `Labb5_Yatzy/lib/` respektive `Labb2_Quoridor/`. Labb5 körs med `./test.sh`.
- **Labb3**: starta `Server4713` och sedan `RPS` (grafisk) eller `TextClient`. `RPSSkel`, `Server4713` och `Gameboard` är kursens utgångskod.
- **Labb4**: `make` plockar ut Java-filerna ur `labb4.nw` och bygger PDF:en, `make run` kör testerna.
