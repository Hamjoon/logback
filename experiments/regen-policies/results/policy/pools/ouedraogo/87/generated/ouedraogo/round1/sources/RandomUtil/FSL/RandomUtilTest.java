package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Random;

import static org.junit.Assert.*;

public class RandomUtilTest {

    // keep a reference to the original Random so we can restore it after each test
    private final Random originalRandom = getCurrentRandom();

    /**
     * Helper that uses reflection to replace the private static {@code random}
     * field inside {@link RandomUtil}.
     */
    private void setRandom(Random newRandom) {
        try {
            Field f = RandomUtil.class.getDeclaredField("random");
            f.setAccessible(true);
            f.set(null, newRandom); // static field -> null target
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Random getCurrentRandom() {
        try {
            Field f = RandomUtil.class.getDeclaredField("random");
            f.setAccessible(true);
            return (Random) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @After
    public void restoreRandom() {
        // make sure other tests are not affected by the manipulation we performed
        setRandom(originalRandom);
    }

    // -----------------------------------------------------------------------
    // Tests for getRandomServerPort()
    // -----------------------------------------------------------------------

    @Test
    public void testGetRandomServerPort_LowerBoundary() {
        // force nextInt(20000) to return 0  -> expected port = 1024
        setRandom(new Random() {
            @Override
            public int nextInt(int bound) {
                assertEquals("Bound should be 20000", 20000, bound);
                return 0;
            }
        });

        int port = RandomUtil.getRandomServerPort();
        assertEquals("When nextInt returns 0 the port must be 1024", 1024, port);
    }

    @Test
    public void testGetRandomServerPort_UpperBoundary() {
        // force nextInt(20000) to return 19999 -> expected port = 19999 + 1024 = 21023
        setRandom(new Random() {
            @Override
            public int nextInt(int bound) {
                assertEquals("Bound should be 20000", 20000, bound);
                return 19999;
            }
        });

        int port = RandomUtil.getRandomServerPort();
        assertEquals("When nextInt returns 19999 the port must be 21023", 21023, port);
    }

    @Test
    public void testGetRandomServerPort_Range() {
        // Use the default Random (restored after each test) and just verify the range.
        // Run the method many times to increase confidence.
        for (int i = 0; i < 10_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue("Port must be >= 1024", port >= 1024);
            assertTrue("Port must be <= 21023", port <= 21023);
        }
    }

    // -----------------------------------------------------------------------
    // Tests for getPositiveInt()
    // -----------------------------------------------------------------------

    @Test
    public void testGetPositiveInt_WithPositiveValue() {
        // nextInt() returns a positive number; the method must return it unchanged.
        setRandom(new Random() {
            @Override
            public int nextInt() {
                return 123456;
            }
        });

        int result = RandomUtil.getPositiveInt();
        assertEquals("Positive input should be returned unchanged", 123456, result);
    }

    @Test
    public void testGetPositiveInt_WithNegativeValue() {
        // nextInt() returns a negative number (not Integer.MIN_VALUE);
        // the method should flip the sign.
        setRandom(new Random() {
            @Override
            public int nextInt() {
                return -98765;
            }
        });

        int result = RandomUtil.getPositiveInt();
        assertEquals("Negative input should be flipped to positive", 98765, result);
    }

    @Test
    public void testGetPositiveInt_WithIntegerMinValue() {
        // Integer.MIN_VALUE cannot be negated (overflow), so the method will
        // return the same negative value. This test documents the edge‑case.
        setRandom(new Random() {
            @Override
            public int nextInt() {
                return Integer.MIN_VALUE;
            }
        });

        int result = RandomUtil.getPositiveInt();
        assertEquals("Integer.MIN_VALUE stays negative because of overflow", Integer.MIN_VALUE, result);
    }

    @Test
    public void testGetPositiveInt_SequenceOfValues() {
        // Provide a deterministic sequence: -5, Integer.MIN_VALUE, 0, 42
        // Verify each outcome according to the specification.
        setRandom(new SequenceRandom(-5, Integer.MIN_VALUE, 0, 42));

        // 1) -5 -> 5
        assertEquals(5, RandomUtil.getPositiveInt());

        // 2) Integer.MIN_VALUE -> still Integer.MIN_VALUE (negative)
        assertEquals(Integer.MIN_VALUE, RandomUtil.getPositiveInt());

        // 3) 0 -> 0
        assertEquals(0, RandomUtil.getPositiveInt());

        // 4) 42 -> 42
        assertEquals(42, RandomUtil.getPositiveInt());
    }

    /**
     * Simple {@link Random} subclass that returns a predefined sequence of
     * {@code int} values each time {@link #nextInt()} is called.
     */
    private static class SequenceRandom extends Random {
        private final int[] sequence;
        private int index = 0;

        SequenceRandom(int... values) {
            this.sequence = values.clone();
        }

        @Override
        public int nextInt() {
            int value = sequence[index];
            index = (index + 1) % sequence.length;
            return value;
        }

        // The other overload is not used by RandomUtil but we keep the default
        // implementation to avoid accidental misuse.
        @Override
        public int nextInt(int bound) {
            return super.nextInt(bound);
        }
    }
}
