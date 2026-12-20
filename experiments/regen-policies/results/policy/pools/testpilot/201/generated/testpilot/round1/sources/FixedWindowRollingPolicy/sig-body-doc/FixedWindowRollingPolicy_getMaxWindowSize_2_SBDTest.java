package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 *
 * The method is {@code protected}, but because this test resides in the same
 * package it can invoke it directly. The expected value is the value of the
 * private (or protected) static constant {@code MAX_WINDOW_SIZE} defined in
 * {@link FixedWindowRollingPolicy}. The test obtains that constant via reflection
 * to avoid hard‑coding the numeric value.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_SBDTest {

    @Test
    public void testGetMaxWindowSize() throws Exception {
        // Arrange: create a policy instance
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Act: invoke the method under test
        int actualMaxWindowSize = policy.getMaxWindowSize();

        // Retrieve the expected constant value via reflection
        Field maxWindowSizeField = FixedWindowRollingPolicy.class.getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        int expectedMaxWindowSize = (int) maxWindowSizeField.get(null); // static field, instance is null

        // Assert: the method returns the constant value
        assertEquals("FixedWindowRollingPolicy#getMaxWindowSize() should return the MAX_WINDOW_SIZE constant",
                expectedMaxWindowSize, actualMaxWindowSize);
    }
}
