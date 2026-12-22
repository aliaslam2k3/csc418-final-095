package pk.edu.comsats.csc418;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** score(x) = x * 7 + 4 for registration number 095. */
class ScoreTest {

    private final Calculator calc = new Calculator();

    @Test
    void scoreOfFiveIs39() {
        assertEquals(39, calc.score(5));
    }

    @Test
    void scoreOfZeroIsTheConstant() {
        assertEquals(4, calc.score(0));
    }

    @Test
    void scoreOfNegativeNumber() {
        assertEquals(-10, calc.score(-2));
    }

    @Test
    void scoreOfLargestIntDoesNotOverflow() {
        assertEquals(15032385533L, calc.score(Integer.MAX_VALUE));
    }
}
