package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Random;

/**
 * Comprehensive tests for {@link RandomUtil}.
 *
 * The tests manipulate the private static {@code Random} instance inside {@code RandomUtil}
 * via reflection so that the behaviour of the methods can be exercised deterministically.
 * After each test the original {@code Random} instance is restored to avoid cross‑test
 * interference.
 */
public class RandomUtilTest {

    /**
     * Helper to replace the private static {@code random} field in {@link RandomUtil}
     * with a supplied {@link Random} (or mock) and return the original value.
     */
    private Random replaceRandom(Random newRandom) throws Exception {
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        Random original = (Random) randomField.get(null);
        randomField.set(null, newRandom);
        return original;
    }

    /**
     * Restores the original {@code random} instance after a test.
     */
    private void restoreRandom(Random original) throws Exception {
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        randomField.set(null, original);
    }

    @Test
    public void testGetRandomServerPort_Range() {
        // No mocking – just verify that the value is always within the expected bounds.
        for (int i = 0; i < 1000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertThat("Port should be >= 1024", port, Matchers.greaterThanOrEqualTo(1024));
            assertThat("Port should be <= 21023", port, Matchers.lessThanOrEqualTo(21023));
        }
    }

    @Test
    public void testGetRandomServerPort_DeterministicLowBound() throws Exception {
        Random mockRandom = Mockito.mock(Random.class);
        Mockito.when(mockRandom.nextInt(20000)).thenReturn(0); // lowest possible value

        Random original = replaceRandom(mockRandom);
        try {
            int port = RandomUtil.getRandomServerPort();
            assertEquals("When nextInt returns 0, port must be 1024", 1024, port);
        } finally {
            restoreRandom(original);
        }
    }

    @Test
    public void testGetRandomServerPort_DeterministicHighBound() throws Exception {
        Random mockRandom = Mockito.mock(Random.class);
        Mockito.when(mockRandom.nextInt(20000)).thenReturn(19999); // highest possible value

        Random original = replaceRandom(mockRandom);
        try {
            int port = RandomUtil.getRandomServerPort();
            assertEquals("When nextInt returns 19999, port must be 21023", 21023, port);
        } finally {
            restoreRandom(original);
        }
    }

    @Test
    public void testGetPositiveInt_NonNegativeResult() {
        // Run many iterations to be reasonably confident that the method never returns a negative value.
        for (int i = 0; i < 1000; i++) {
            int value = RandomUtil.getPositiveInt();
            assertThat("Result should never be negative", value, Matchers.greaterThanOrEqualTo(0));
        }
    }

    @Test
    public void testGetPositiveInt_DeterministicPositive() throws Exception {
        Random mockRandom = Mockito.mock(Random.class);
        Mockito.when(mockRandom.nextInt()).thenReturn(42); // already positive

        Random original = replaceRandom(mockRandom);
        try {
            int result = RandomUtil.getPositiveInt();
            assertEquals("Positive input must be returned unchanged", 42, result);
        } finally {
            restoreRandom(original);
        }
    }

    @Test
    public void testGetPositiveInt_DeterministicNegative() throws Exception {
        Random mockRandom = Mockito.mock(Random.class);
        Mockito.when(mockRandom.nextInt()).thenReturn(-7); // negative, simple case

        Random original = replaceRandom(mockRandom);
        try {
            int result = RandomUtil.getPositiveInt();
            assertEquals("Negative input should be negated", 7, result);
        } finally {
            restoreRandom(original);
        }
    }

    @Test
    public void testGetPositiveInt_DeterministicMinValueEdgeCase() throws Exception {
        Random mockRandom = Mockito.mock(Random.class);
        // Integer.MIN_VALUE = -2147483648; negating it overflows and stays negative.
        Mockito.when(mockRandom.nextInt()).thenReturn(Integer.MIN_VALUE);

        Random original = replaceRandom(mockRandom);
        try {
            int result = RandomUtil.getPositiveInt();
            // According to the implementation, the value remains Integer.MIN_VALUE.
            assertEquals("Negating Integer.MIN_VALUE should still be Integer.MIN_VALUE", Integer.MIN_VALUE, result);
            assertTrue("Result is negative as per Java overflow rules", result < 0);
        } finally {
            restoreRandom(original);
        }
    }
}
