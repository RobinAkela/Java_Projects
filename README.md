# Java_Projects

Mindre och större Java-projekt, från matematisk modellering till spel, nätverk och designmönster.

| Projekt | Innehåll |
|---|---|
| [n_dimensional_linear_calc](n_dimensional_linear_calc) | Längden av en bruten linje genom punkter i ett n-dimensionellt rum |
| [LunarLander](1_LunarLander) | Simulering av en månlandare, i text och med grafiskt gränssnitt, plus en autopilot |
| [Quoridor](2_Quoridor) | Brädspelet Quoridor byggt med MVC och Observer, med grafisk vy och textvy samt JUnit-tester |
| [SSP](3_SSP) | Sten-sax-påse mot en server över TCP-sockets, med grafisk klient och textklient |
| [Design](4_Design) | Designmönster: Composite (en resväska) och inkapsling med paket (Human), skrivet som noweb-dokument |
| [Yatzy](5_Yatzy) | Poängräkning i Yatzy utvecklad med testdriven utveckling (TDD) |

## Köra projekten

- **Projekt 1** kräver kursens `lunarlander.jar` i samma mapp (ingår inte här). Kommandona står överst i källfilerna.
- **Projekt 2** och **5** använder JUnit 5. Ladda ner
  [`junit-platform-console-standalone-1.14.4.jar`](https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.14.4/)
  och lägg den i `5_Yatzy/lib/` respektive `2_Quoridor/`. Projekt 5 körs med `./test.sh`.
- **Projekt 3**: starta `Server4713` och sedan `RPS` (grafisk) eller `TextClient`. `RPSSkel`, `Server4713` och `Gameboard` är utgångskod.
- **Projekt 4**: `make` plockar ut Java-filerna ur `design.nw` och bygger PDF:en, `make run` kör testerna.
