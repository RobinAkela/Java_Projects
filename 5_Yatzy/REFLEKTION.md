# Projekt 5 – Reflektion

Testerna körs med `./test.sh`.

## a) TDD-processen

Varje kategori gjordes i en egen cykel med tre commits. I RED skrevs testerna först och kördes för att se att de föll. I GREEN skrevs minsta möjliga kod för att få dem gröna, även om den blev ful. I REFACTOR städades koden med testerna som skydd, och sedan pushades allt. Testerna i steg 8 var gröna direkt och har därför prefixet `TEST:`.

## b) Testdesign

**4 4 4 4 6 ger 0 i två par.** Ett fyrtal kan se ut som två par om man bara räknar antal par. Testet tvingar koden att kräva två olika värden.

**2 2 2 2 6 och 2 2 2 2 2 ger 0 i kåk.** En enkel lösning som bara kollar "två olika värden" eller "minst tre och minst två" godkänner dem felaktigt.

## c) Logiskt fel

Stege kan felaktigt avgöras med summan (15 eller 20). Det fungerar för exemplen i instruktionen, men 1 1 3 5 5 har också summan 15 utan att vara en stege. Testet `straightIsNotDetectedBySumAlone` fångar det.

## d) Refactoring

`onePair` och `threeOfAKind` var nästan identiska och slogs ihop till `nOfAKind(groupSize)`. Efter det blev fyrtal en enda rad, och Yatzy kunde använda samma metod.

## e) TDD-reflektion

Testerna tvingade fram beslut om gränsfallen innan koden fanns. Hjälpmetoderna kom till först när det fanns två kopior att slå ihop, så designen växte fram i stället för att planeras i förväg. Eftersom alla tester går genom `score(dice, category)` kunde insidan skrivas om i steg 7 utan att något test behövde ändras.
