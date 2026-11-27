import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

// TDD Processen: git log --oneline --reverse
// Röda tester: git show <RED-commit>

class YatzyTest {

    private static void assertScore(int expected, Category category, int... dice) {
        assertEquals(expected, Yatzy.score(dice, category));
    }

    // ---- Steg 1: Övre sektionen ----

    @Test
    void onesSumsAllOnes() {
        assertScore(2, Category.ONES, 1, 1, 3, 5, 6);
    }

    @Test
    void twosSumsAllTwos() {
        assertScore(6, Category.TWOS, 2, 2, 2, 4, 6);
    }

    @Test
    void threesSumsAllThrees() {
        assertScore(9, Category.THREES, 3, 3, 3, 5, 6);
    }

    @Test
    void foursSumsAllFours() {
        assertScore(8, Category.FOURS, 4, 1, 4, 2, 6);
    }

    @Test
    void fivesWithSingleFiveGivesFive() {
        assertScore(5, Category.FIVES, 1, 1, 3, 5, 6);
    }

    @Test
    void sixesWithFourSixesGives24() {
        assertScore(24, Category.SIXES, 6, 6, 1, 6, 6);
    }

    @Test
    void upperSectionGivesZeroWhenNoDieHasTheValue() {
        int[] dice = {1, 1, 3, 5, 6};
        assertScore(0, Category.TWOS, dice);
        assertScore(0, Category.FOURS, dice);
    }

    @Test
    void upperSectionCountsAllFiveDiceWhenAllHaveTheValue() {
        assertScore(5, Category.ONES, 1, 1, 1, 1, 1);
        assertScore(30, Category.SIXES, 6, 6, 6, 6, 6);
    }

    @Test
    void upperSectionOnlyCountsTheRequestedValue() {
        int[] dice = {1, 2, 3, 4, 5};
        assertScore(1, Category.ONES, dice);
        assertScore(2, Category.TWOS, dice);
        assertScore(3, Category.THREES, dice);
        assertScore(4, Category.FOURS, dice);
        assertScore(5, Category.FIVES, dice);
        assertScore(0, Category.SIXES, dice);
    }

    // ---- Steg 2: Ett par ----

    @Test
    void onePairGivesSumOfThePair() {
        assertScore(6, Category.ONE_PAIR, 3, 3, 1, 5, 6);
    }

    @Test
    void onePairUsesTheHighestPairWhenThereAreTwoPairs() {
        assertScore(10, Category.ONE_PAIR, 2, 2, 5, 5, 6);
        assertScore(8, Category.ONE_PAIR, 2, 2, 4, 4, 6);
    }

    @Test
    void onePairFindsThePairRegardlessOfDiceOrder() {
        assertScore(10, Category.ONE_PAIR, 5, 2, 6, 2, 5);
    }

    @Test
    void onePairCountsOnlyTwoDiceOfAThreeOfAKind() {
        assertScore(6, Category.ONE_PAIR, 3, 3, 3, 5, 6);
    }

    @Test
    void onePairCountsOnlyTwoDiceOfAFourOfAKind() {
        assertScore(4, Category.ONE_PAIR, 2, 2, 2, 2, 6);
    }

    @Test
    void onePairCountsOnlyTwoDiceWhenAllFiveAreEqual() {
        assertScore(8, Category.ONE_PAIR, 4, 4, 4, 4, 4);
    }

    @Test
    void onePairGivesZeroWhenAllDiceAreDifferent() {
        assertScore(0, Category.ONE_PAIR, 1, 2, 3, 4, 6);
    }

    @Test
    void onePairIgnoresAHigherSingleDie() {
        assertScore(2, Category.ONE_PAIR, 1, 1, 4, 5, 6);
    }

    // ---- Steg 3: Två par, tretal och fyrtal ----

    @Test
    void twoPairsGivesSumOfBothPairs() {
        assertScore(14, Category.TWO_PAIRS, 2, 2, 5, 5, 6);
        assertScore(10, Category.TWO_PAIRS, 4, 1, 6, 4, 1);
    }

    @Test
    void twoPairsGivesZeroWithOnlyOnePair() {
        assertScore(0, Category.TWO_PAIRS, 3, 3, 1, 5, 6);
    }

    @Test
    void twoPairsGivesZeroWithoutAnyPair() {
        assertScore(0, Category.TWO_PAIRS, 1, 2, 3, 4, 6);
    }

    @Test
    void twoPairsDoesNotCountFourOfAKindAsTwoPairs() {
        assertScore(0, Category.TWO_PAIRS, 4, 4, 4, 4, 6);
    }

    @Test
    void twoPairsDoesNotCountFiveOfAKindAsTwoPairs() {
        assertScore(0, Category.TWO_PAIRS, 4, 4, 4, 4, 4);
    }

    @Test
    void twoPairsGivesZeroWithOnlyThreeOfAKind() {
        assertScore(0, Category.TWO_PAIRS, 2, 2, 2, 5, 6);
    }

    @Test
    void twoPairsInsideFullHouseCountsTwoDiceFromEachValue() {
        assertScore(16, Category.TWO_PAIRS, 3, 3, 3, 5, 5);
    }

    @Test
    void threeOfAKindGivesSumOfTheThreeDice() {
        assertScore(9, Category.THREE_OF_A_KIND, 3, 3, 3, 5, 6);
        assertScore(6, Category.THREE_OF_A_KIND, 2, 6, 2, 5, 2);
    }

    @Test
    void threeOfAKindGivesZeroWithOnlyAPair() {
        assertScore(0, Category.THREE_OF_A_KIND, 3, 3, 1, 5, 6);
    }

    @Test
    void threeOfAKindGivesZeroWithTwoPairs() {
        assertScore(0, Category.THREE_OF_A_KIND, 2, 2, 5, 5, 6);
    }

    @Test
    void threeOfAKindCountsOnlyThreeDiceOfAFourOfAKind() {
        assertScore(6, Category.THREE_OF_A_KIND, 2, 2, 2, 2, 6);
    }

    @Test
    void threeOfAKindCountsOnlyThreeDiceWhenAllFiveAreEqual() {
        assertScore(6, Category.THREE_OF_A_KIND, 2, 2, 2, 2, 2);
    }

    @Test
    void threeOfAKindInFullHouseIgnoresThePair() {
        assertScore(9, Category.THREE_OF_A_KIND, 3, 3, 3, 5, 5);
        assertScore(18, Category.THREE_OF_A_KIND, 2, 2, 6, 6, 6);
    }

    @Test
    void fourOfAKindGivesSumOfTheFourDice() {
        assertScore(20, Category.FOUR_OF_A_KIND, 5, 5, 5, 5, 2);
        assertScore(8, Category.FOUR_OF_A_KIND, 2, 6, 2, 2, 2);
    }

    @Test
    void fourOfAKindGivesZeroWithOnlyThreeOfAKind() {
        assertScore(0, Category.FOUR_OF_A_KIND, 2, 2, 2, 5, 6);
    }

    @Test
    void fourOfAKindGivesZeroWithFullHouse() {
        assertScore(0, Category.FOUR_OF_A_KIND, 3, 3, 3, 5, 5);
    }

    @Test
    void fourOfAKindCountsOnlyFourDiceWhenAllFiveAreEqual() {
        assertScore(8, Category.FOUR_OF_A_KIND, 2, 2, 2, 2, 2);
    }

    // ---- Steg 4: Stegar ----

    @Test
    void smallStraightGives15() {
        assertScore(15, Category.SMALL_STRAIGHT, 1, 2, 3, 4, 5);
    }

    @Test
    void smallStraightDoesNotRequireSortedDice() {
        assertScore(15, Category.SMALL_STRAIGHT, 5, 3, 1, 4, 2);
    }

    @Test
    void smallStraightGivesZeroWhenFiveIsReplacedBySix() {
        assertScore(0, Category.SMALL_STRAIGHT, 1, 2, 3, 4, 6);
    }

    @Test
    void smallStraightGivesZeroWithADuplicatedValue() {
        assertScore(0, Category.SMALL_STRAIGHT, 1, 2, 3, 3, 4);
    }

    @Test
    void smallStraightGivesZeroForLargeStraight() {
        assertScore(0, Category.SMALL_STRAIGHT, 2, 3, 4, 5, 6);
    }

    @Test
    void smallStraightGivesZeroWhenAllDiceAreEqual() {
        assertScore(0, Category.SMALL_STRAIGHT, 3, 3, 3, 3, 3);
    }

    @Test
    void largeStraightGives20() {
        assertScore(20, Category.LARGE_STRAIGHT, 2, 3, 4, 5, 6);
    }

    @Test
    void largeStraightDoesNotRequireSortedDice() {
        assertScore(20, Category.LARGE_STRAIGHT, 6, 4, 2, 5, 3);
    }

    @Test
    void largeStraightGivesZeroForSmallStraight() {
        assertScore(0, Category.LARGE_STRAIGHT, 1, 2, 3, 4, 5);
    }

    @Test
    void largeStraightGivesZeroWhenTwoIsReplacedByOne() {
        assertScore(0, Category.LARGE_STRAIGHT, 1, 3, 4, 5, 6);
    }

    @Test
    void largeStraightGivesZeroWithADuplicatedValue() {
        assertScore(0, Category.LARGE_STRAIGHT, 2, 3, 4, 6, 6);
    }

    // ---- Steg 5: Kåk ----

    @Test
    void fullHouseGivesSumOfAllDice() {
        assertScore(19, Category.FULL_HOUSE, 3, 3, 3, 5, 5);
    }

    @Test
    void fullHouseWorksWhenThreeOfAKindIsTheLowerValue() {
        assertScore(18, Category.FULL_HOUSE, 2, 2, 2, 6, 6);
    }

    @Test
    void fullHouseWorksWhenThreeOfAKindIsTheHigherValue() {
        assertScore(22, Category.FULL_HOUSE, 2, 2, 6, 6, 6);
    }

    @Test
    void fullHouseDoesNotRequireSortedDice() {
        assertScore(19, Category.FULL_HOUSE, 5, 3, 5, 3, 3);
    }

    @Test
    void fullHouseGivesZeroForFourOfAKind() {
        assertScore(0, Category.FULL_HOUSE, 2, 2, 2, 2, 6);
    }

    @Test
    void fullHouseGivesZeroWhenAllFiveAreEqual() {
        assertScore(0, Category.FULL_HOUSE, 2, 2, 2, 2, 2);
    }

    @Test
    void fullHouseGivesZeroForThreeOfAKindWithoutPair() {
        assertScore(0, Category.FULL_HOUSE, 2, 2, 2, 5, 6);
    }

    @Test
    void fullHouseGivesZeroForTwoPairs() {
        assertScore(0, Category.FULL_HOUSE, 2, 2, 5, 5, 6);
    }

    @Test
    void fullHouseGivesZeroWhenAllDiceAreDifferent() {
        assertScore(0, Category.FULL_HOUSE, 1, 2, 3, 4, 5);
    }

    // ---- Steg 6: Chans och Yatzy ----

    @Test
    void chanceGivesSumOfAllDice() {
        assertScore(19, Category.CHANCE, 1, 3, 4, 5, 6);
    }

    @Test
    void chanceIgnoresWhichCombinationTheDiceForm() {
        assertScore(17, Category.CHANCE, 3, 3, 3, 3, 5);
        assertScore(15, Category.CHANCE, 1, 2, 3, 4, 5);
        assertScore(19, Category.CHANCE, 3, 3, 3, 5, 5);
    }

    @Test
    void chanceLowestPossibleScoreIsFive() {
        assertScore(5, Category.CHANCE, 1, 1, 1, 1, 1);
    }

    @Test
    void chanceHighestPossibleScoreIsThirty() {
        assertScore(30, Category.CHANCE, 6, 6, 6, 6, 6);
    }

    @Test
    void yatzyGives50WhenAllFiveDiceAreEqual() {
        assertScore(50, Category.YATZY, 6, 6, 6, 6, 6);
        assertScore(50, Category.YATZY, 1, 1, 1, 1, 1);
    }

    @Test
    void yatzyGivesZeroWithFourOfAKind() {
        assertScore(0, Category.YATZY, 5, 5, 5, 5, 4);
        assertScore(0, Category.YATZY, 4, 5, 5, 5, 5);
    }

    @Test
    void yatzyGivesZeroWithFullHouse() {
        assertScore(0, Category.YATZY, 3, 3, 3, 5, 5);
    }

    @Test
    void yatzyGivesZeroWithMixedDice() {
        assertScore(0, Category.YATZY, 1, 2, 3, 4, 5);
    }

    @Test
    void fiveEqualDiceScoreDifferentlyInOtherCategories() {
        assertScore(50, Category.YATZY, 5, 5, 5, 5, 5);
        assertScore(20, Category.FOUR_OF_A_KIND, 5, 5, 5, 5, 5);
        assertScore(0, Category.FULL_HOUSE, 5, 5, 5, 5, 5);
        assertScore(25, Category.CHANCE, 5, 5, 5, 5, 5);
    }

    // ---- Steg 7: Komplett poängmotor ----

    @Test
    void allCategoriesCanBeScoredThroughTheSameInterface() {
        assertScore(19, Category.FULL_HOUSE, 3, 3, 3, 5, 5);
        assertScore(15, Category.SMALL_STRAIGHT, 1, 2, 3, 4, 5);
        assertScore(50, Category.YATZY, 6, 6, 6, 6, 6);
        assertEquals(15, Category.values().length);
        for (Category category : Category.values()) {
            Yatzy.score(new int[] {1, 2, 3, 4, 5}, category);
        }
    }

    @Test
    void scoreDoesNotModifyTheDiceArray() {
        int[] dice = {5, 3, 1, 4, 2};
        for (Category category : Category.values()) {
            Yatzy.score(dice, category);
        }
        assertEquals("[5, 3, 1, 4, 2]", java.util.Arrays.toString(dice));
    }

    @Test
    void scoreRejectsTooFewDice() {
        assertThrows(IllegalArgumentException.class,
                () -> Yatzy.score(new int[] {1, 2, 3, 4}, Category.CHANCE));
    }

    @Test
    void scoreRejectsTooManyDice() {
        assertThrows(IllegalArgumentException.class,
                () -> Yatzy.score(new int[] {1, 2, 3, 4, 5, 6}, Category.CHANCE));
    }

    @Test
    void scoreRejectsDieValueBelowOne() {
        assertThrows(IllegalArgumentException.class,
                () -> Yatzy.score(new int[] {0, 2, 3, 4, 5}, Category.CHANCE));
    }

    @Test
    void scoreRejectsDieValueAboveSix() {
        assertThrows(IllegalArgumentException.class,
                () -> Yatzy.score(new int[] {1, 2, 3, 4, 7}, Category.SIXES));
    }

    // ---- Steg 8: Tester som ska avslöja logiska fel i alternativa implementationer ----

    // Fel 1: stege avgörs genom att bara jämföra tärningssumman med 15 respektive 20.
    @Test
    void straightIsNotDetectedBySumAlone() {
        assertScore(0, Category.SMALL_STRAIGHT, 1, 1, 3, 5, 5); // summa 15 men ingen stege
        assertScore(0, Category.LARGE_STRAIGHT, 2, 2, 4, 6, 6); // summa 20 men ingen stege
        assertScore(0, Category.LARGE_STRAIGHT, 4, 4, 4, 4, 4); // summa 20 men ingen stege
    }

    // Fel 2: off-by-one i loopen över tärningsvärden (< 6 i stället för <= 6) så att sexor aldrig räknas som par.
    @Test
    void twoPairsIncludesTheHighestAndLowestFaceValues() {
        assertScore(22, Category.TWO_PAIRS, 6, 6, 5, 5, 1);
        assertScore(14, Category.TWO_PAIRS, 1, 1, 6, 6, 3);
    }

    // Fel 3: Yatzy avgörs genom att bara jämföra första och sista tärningen (som om listan vore sorterad).
    @Test
    void yatzyRequiresAllFiveDiceToBeEqualNotJustFirstAndLast() {
        assertScore(0, Category.YATZY, 5, 1, 2, 3, 5);
        assertScore(0, Category.YATZY, 5, 5, 4, 5, 5);
    }
}
