package pk.edu.comsats.csc418;

public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    /** Personal formula for N = 95: K = (95 mod 9) + 2 = 7, C = 95 mod 13 = 4. */
    public long score(int x) {
        return x * 7L + 4;
    }
}
