package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link RandomUtil}.
 *
 * <p>The class under test uses a single static {@link java.util.Random}
 * instance. Because we are not allowed to replace or mock that instance,
 * the tests verify the contract of the public methods by checking
 * invariants (range, sign) and by exercising the methods many times to
 * gain confidence that the random behaviour is correct.</p>
 *
 * @author OpenAI ChatGPT
 */
public class RandomUtilTest {

    /**
     * The port returned by {@link RandomUtil#getRandomServerPort()} must be
     * in the range [1024, 21023] (inclusive). This test calls the method
     * repeatedly and asserts the invariant holds for every result.
     */
    @Test
    public void testGetRandomServerPortWithinRange() {
        final int lowerBound = 1024;
        final int upperBound = 1024 + 20000 - 1; // 21023

        for (int i = 0; i < 10_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue("Port should be >= " + lowerBound + " but was " + port,
                       port >= lowerBound);
            assertTrue("Port should be <= " + upperBound + " but was " + port,
                       port <= upperBound);
        }
    }

    /**
     * Over many invocations the method should produce more than one distinct
     * port value, indicating that the underlying {@link java.util.Random}
     * is indeed used and not returning a constant.
     */
    @Test
    public void testGetRandomServerPortProducesDifferentValues() {
        Set<Integer> distinctPorts = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            distinctPorts.add(RandomUtil.getRandomServerPort());
        }
        // With a uniform random over 20 000 values, seeing only one distinct
        // value after 1 000 draws is astronomically unlikely.
        assertTrue("Expected more than one distinct port value", distinctPorts.size() > 1);
    }

    /**
     * {@link RandomUtil#getPositiveInt()} must never return a negative value
     * except when the underlying random integer is {@link Integer#MIN_VALUE},
     * because negating that value overflows and yields the same negative number.
     * This test checks that the result is either non‑negative or exactly
     * {@code Integer.MIN_VALUE}.
     */
    @Test
    public void testGetPositiveIntNeverNegativeExceptMinValue() {
        for (int i = 0; i < 10_000; i++) {
            int value = RandomUtil.getPositiveInt();
            boolean isNonNegative = value >= 0;
            boolean isMinValue = value == Integer.MIN_VALUE;
            assertTrue("Returned value should be >=0 or Integer.MIN_VALUE, but was " + value,
                       isNonNegative || isMinValue);
        }
    }

    /**
     * The method should return a variety of values; it must not always return
     * the same number. This test collects results from many calls and asserts
     * that more than one distinct value appears.
     */
    @Test
    public void testGetPositiveIntProducesDifferentValues() {
        Set<Integer> distinctValues = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            distinctValues.add(RandomUtil.getPositiveInt());
        }
        assertTrue("Expected more than one distinct positive int value", distinctValues.size() > 1);
    }

    /**
     * Edge‑case test: call the methods many times to ensure they never throw
     * unexpected exceptions (e.g., due to negative bounds).
     */
    @Test
    public void testMethodsDoNotThrowExceptionsUnderHeavyLoad() {
        for (int i = 0; i < 100_000; i++) {
            // No assertions; the mere successful execution is the test.
            RandomUtil.getRandomServerPort();
            RandomUtil.getPositiveInt();
        }
    }
}
