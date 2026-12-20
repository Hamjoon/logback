package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Random;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RandomUtilTest {

    /* -------------------------------------------------------------------- */
    /* Helper to replace the private static Random field via reflection.   */
    /* -------------------------------------------------------------------- */
    private Random originalRandom;

    private void setRandom(Random newRandom) throws Exception {
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        // keep the original to restore later
        originalRandom = (Random) randomField.get(null);
        randomField.set(null, newRandom);
    }

    private void restoreRandom() throws Exception {
        if (originalRandom != null) {
            Field randomField = RandomUtil.class.getDeclaredField("random");
            randomField.setAccessible(true);
            randomField.set(null, originalRandom);
            originalRandom = null;
        }
    }

    @After
    public void tearDown() throws Exception {
        restoreRandom();
    }

    /* -------------------------------------------------------------------- */
    /* 1. Basic functional tests                                             */
    /* -------------------------------------------------------------------- */

    @Test
    public void testGetRandomServerPortWithinRange() {
        // Call many times to increase confidence that the range is respected
        for (int i = 0; i < 1000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertThat(port, allOf(greaterThanOrEqualTo(1024), lessThanOrEqualTo(21023)));
        }
    }

    @Test
    public void testGetPositiveIntAlwaysNonNegative() {
        for (int i = 0; i < 1000; i++) {
            int val = RandomUtil.getPositiveInt();
            assertThat(val, greaterThanOrEqualTo(0));
        }
    }

    /* -------------------------------------------------------------------- */
    /* 2. Edge‑case tests for getRandomServerPort()                         */
    /* -------------------------------------------------------------------- */

    @Test
    public void testGetRandomServerPortLowerBound() throws Exception {
        // Random.nextInt() should return 0
        Random stub = new Random() {
            @Override
            public int nextInt(int bound) {
                assertEquals(20000, bound);
                return 0;
            }
        };
        setRandom(stub);
        int port = RandomUtil.getRandomServerPort();
        assertEquals(1024, port);
    }

    @Test
    public void testGetRandomServerPortUpperBound() throws Exception {
        // Random.nextInt() should return 19999 (max for bound 20000)
        Random stub = new Random() {
            @Override
            public int nextInt(int bound) {
                assertEquals(20000, bound);
                return 19999;
            }
        };
        setRandom(stub);
        int port = RandomUtil.getRandomServerPort();
        assertEquals(21023, port);
    }

    /* -------------------------------------------------------------------- */
    /* 3. Edge‑case tests for getPositiveInt()                              */
    /* -------------------------------------------------------------------- */

    @Test
    public void testGetPositiveIntWithNegativeInput() throws Exception {
        Random stub = new Random() {
            @Override
            public int nextInt() {
                return -123;
            }
        };
        setRandom(stub);
        int result = RandomUtil.getPositiveInt();
        assertEquals(123, result);
    }

    @Test
    public void testGetPositiveIntWithZero() throws Exception {
        Random stub = new Random() {
            @Override
            public int nextInt() {
                return 0;
            }
        };
        setRandom(stub);
        int result = RandomUtil.getPositiveInt();
        assertEquals(0, result);
    }

    @Test
    public void testGetPositiveIntWithPositiveInput() throws Exception {
        Random stub = new Random() {
            @Override
            public int nextInt() {
                return 456;
            }
        };
        setRandom(stub);
        int result = RandomUtil.getPositiveInt();
        assertEquals(456, result);
    }

    @Test
    public void testGetPositiveIntWithMinValue() throws Exception {
        Random stub = new Random() {
            @Override
            public int nextInt() {
                return Integer.MIN_VALUE;
            }
        };
        setRandom(stub);
        int result = RandomUtil.getPositiveInt();
        // Negating Integer.MIN_VALUE overflows and yields the same negative value.
        assertEquals(Integer.MIN_VALUE, result);
    }
}
