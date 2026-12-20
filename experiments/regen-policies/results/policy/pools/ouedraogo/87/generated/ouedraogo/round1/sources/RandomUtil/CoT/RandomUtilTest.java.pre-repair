package ch.qos.logback.core.testUtil;

// imports required for the tests
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.util.Random;

/**
 * Test suite for {@link RandomUtil}.
 *
 * The tests cover:
 *  • basic sanity checks,
 *  • boundary conditions for the generated server port,
 *  • the “make‑positive” logic, including the overflow edge case.
 *
 * The private static {@code Random} instance inside {@code RandomUtil}
 * is replaced via reflection with a deterministic {@code FixedRandom}
 * so that edge‑case values can be forced.
 */
public class RandomUtilTest {

    /* -------------------------------------------------------------
     * Helper class – deterministic Random
     * ------------------------------------------------------------- */
    private static class FixedRandom extends Random {
        private final int[] values;
        private int cursor = 0;

        FixedRandom(int... values) {
            this.values = values.clone();
        }

        private int nextValue() {
            int v = values[cursor];
            cursor = (cursor + 1) % values.length;
            return v;
        }

        @Override
        public int nextInt() {
            return nextValue();
        }

        @Override
        public int nextInt(int bound) {
            // The test supplies values that already respect the bound.
            return nextValue();
        }
    }

    /* -------------------------------------------------------------
     * Reflection utilities to swap the Random instance
     * ------------------------------------------------------------- */
    private Random originalRandom;

    @Before
    public void captureOriginalRandom() throws Exception {
        java.lang.reflect.Field f = RandomUtil.class.getDeclaredField("random");
        f.setAccessible(true);
        originalRandom = (Random) f.get(null);
    }

    @After
    public void restoreOriginalRandom() throws Exception {
        setRandom(originalRandom);
    }

    private void setRandom(Random r) throws Exception {
        java.lang.reflect.Field f = RandomUtil.class.getDeclaredField("random");
        f.setAccessible(true);
        f.set(null, r);
    }

    /* -------------------------------------------------------------
     * Basic (non‑deterministic) sanity tests
     * ------------------------------------------------------------- */
    @Test
    public void basicGetRandomServerPort() {
        int port = RandomUtil.getRandomServerPort();
        // sanity – method should return a non‑negative int
        assertTrue(port >= 0);
    }

    @Test
    public void basicGetPositiveInt() {
        // just ensures the method executes without throwing
        int v = RandomUtil.getPositiveInt();
        assertTrue(true);
    }

    /* -------------------------------------------------------------
     * Edge‑case tests for getRandomServerPort()
     * ------------------------------------------------------------- */
    @Test
    public void getRandomServerPort_returnsLowerBound() throws Exception {
        setRandom(new FixedRandom(0));               // nextInt(20000) -> 0
        int port = RandomUtil.getRandomServerPort();
        assertEquals(1024, port);
    }

    @Test
    public void getRandomServerPort_returnsUpperBound() throws Exception {
        setRandom(new FixedRandom(19999));           // nextInt(20000) -> 19999
        int port = RandomUtil.getRandomServerPort();
        assertEquals(21023, port);
    }

    @Test
    public void getRandomServerPort_isWithinExpectedRange() {
        // Run many times with the real random to verify the contract
        for (int i = 0; i < 1000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue("Port should be >= 1024", port >= 1024);
            assertTrue("Port should be <= 21023", port <= 21023);
        }
    }

    /* -------------------------------------------------------------
     * Edge‑case tests for getPositiveInt()
     * ------------------------------------------------------------- */
    @Test
    public void getPositiveInt_returnsPositiveUnchanged() throws Exception {
        setRandom(new FixedRandom(123));
        int v = RandomUtil.getPositiveInt();
        assertEquals(123, v);
    }

    @Test
    public void getPositiveInt_returnsZeroUnchanged() throws Exception {
        setRandom(new FixedRandom(0));
        int v = RandomUtil.getPositiveInt();
        assertEquals(0, v);
    }

    @Test
    public void getPositiveInt_convertsNegativeToPositive() throws Exception {
        setRandom(new FixedRandom(-456));
        int v = RandomUtil.getPositiveInt();
        assertEquals(456, v);
    }

    @Test
    public void getPositiveInt_handlesIntegerMinValueOverflow() throws Exception {
        setRandom(new FixedRandom(Integer.MIN_VALUE));
        int v = RandomUtil.getPositiveInt();
        // Because -Integer.MIN_VALUE overflows, the result stays negative
        assertEquals(Integer.MIN_VALUE, v);
    }
}
