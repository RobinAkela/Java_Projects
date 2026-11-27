import java.util.Arrays;

/** Poängmotor för Yatzy: beräknar poängen för fem tärningar i en given kategori. */
public final class Yatzy {

    private static final int NUMBER_OF_DICE = 5;
    private static final int LOWEST_FACE = 1;
    private static final int HIGHEST_FACE = 6;
    private static final int NO_FACE = 0;
    private static final int PAIR_SIZE = 2;
    private static final int[] SMALL_STRAIGHT_DICE = {1, 2, 3, 4, 5};
    private static final int[] LARGE_STRAIGHT_DICE = {2, 3, 4, 5, 6};
    private static final int SMALL_STRAIGHT_SCORE = 15;
    private static final int LARGE_STRAIGHT_SCORE = 20;
    private static final int YATZY_SCORE = 50;

    private Yatzy() {
    }

    public static int score(int[] dice, Category category) {
        validate(dice);
        int[] counts = countsPerFace(dice);
        return switch (category) {
            case ONES -> sumOfDiceShowing(1, counts);
            case TWOS -> sumOfDiceShowing(2, counts);
            case THREES -> sumOfDiceShowing(3, counts);
            case FOURS -> sumOfDiceShowing(4, counts);
            case FIVES -> sumOfDiceShowing(5, counts);
            case SIXES -> sumOfDiceShowing(6, counts);
            case ONE_PAIR -> nOfAKind(PAIR_SIZE, counts);
            case TWO_PAIRS -> twoPairs(counts);
            case THREE_OF_A_KIND -> nOfAKind(3, counts);
            case FOUR_OF_A_KIND -> nOfAKind(4, counts);
            case SMALL_STRAIGHT -> isStraight(dice, SMALL_STRAIGHT_DICE) ? SMALL_STRAIGHT_SCORE : 0;
            case LARGE_STRAIGHT -> isStraight(dice, LARGE_STRAIGHT_DICE) ? LARGE_STRAIGHT_SCORE : 0;
            case FULL_HOUSE -> fullHouse(dice, counts);
            case CHANCE -> sumOfAll(dice);
            case YATZY -> nOfAKind(NUMBER_OF_DICE, counts) > 0 ? YATZY_SCORE : 0;
        };
    }

    private static void validate(int[] dice) {
        if (dice.length != NUMBER_OF_DICE) {
            throw new IllegalArgumentException("Det måste vara exakt " + NUMBER_OF_DICE + " tärningar");
        }
        for (int die : dice) {
            if (die < LOWEST_FACE || die > HIGHEST_FACE) {
                throw new IllegalArgumentException("Ogiltigt tärningsvärde: " + die);
            }
        }
    }

    /** Räknar förekomster en gång: counts[v] är antalet tärningar som visar v. */
    private static int[] countsPerFace(int[] dice) {
        int[] counts = new int[HIGHEST_FACE + 1];
        for (int die : dice) {
            counts[die]++;
        }
        return counts;
    }

    private static int sumOfDiceShowing(int faceValue, int[] counts) {
        return faceValue * counts[faceValue];
    }

    /** Summan av de {@code groupSize} tärningarna i den högsta gruppen med minst så många lika, annars 0. */
    private static int nOfAKind(int groupSize, int[] counts) {
        for (int faceValue = HIGHEST_FACE; faceValue >= LOWEST_FACE; faceValue--) {
            if (counts[faceValue] >= groupSize) {
                return groupSize * faceValue;
            }
        }
        return 0;
    }

    private static int twoPairs(int[] counts) {
        int pairCount = 0;
        int sum = 0;
        for (int faceValue = LOWEST_FACE; faceValue <= HIGHEST_FACE; faceValue++) {
            if (counts[faceValue] >= PAIR_SIZE) {
                pairCount++;
                sum += PAIR_SIZE * faceValue;
            }
        }
        return pairCount == 2 ? sum : 0;
    }

    /** Sant om tärningarna, oavsett ordning, är exakt värdena i {@code straight}. */
    private static boolean isStraight(int[] dice, int[] straight) {
        int[] sortedDice = dice.clone();
        Arrays.sort(sortedDice);
        return Arrays.equals(sortedDice, straight);
    }

    private static int fullHouse(int[] dice, int[] counts) {
        boolean hasThreeOfAKind = faceWithExactCount(3, counts) != NO_FACE;
        boolean hasSeparatePair = faceWithExactCount(PAIR_SIZE, counts) != NO_FACE;
        return hasThreeOfAKind && hasSeparatePair ? sumOfAll(dice) : 0;
    }

    /** Ett tärningsvärde som förekommer exakt {@code count} gånger, eller NO_FACE om inget finns. */
    private static int faceWithExactCount(int count, int[] counts) {
        for (int faceValue = HIGHEST_FACE; faceValue >= LOWEST_FACE; faceValue--) {
            if (counts[faceValue] == count) {
                return faceValue;
            }
        }
        return NO_FACE;
    }

    private static int sumOfAll(int[] dice) {
        int sum = 0;
        for (int die : dice) {
            sum += die;
        }
        return sum;
    }
}
