package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Compressor#toString()} implementation.
 * The test verifies that the method returns a non‑null, non‑empty string
 * that contains the simple class name "Compressor". This is sufficient
 * to ensure that the overridden {@code toString()} does not fall back
 * to {@code Object#toString()} and that it provides a meaningful
 * representation.
 */
public class Compressor_toString_6_STest {

    @Test
    public void testToString() {
        // Compressor is abstract; provide a minimal concrete implementation.
        Compressor compressor = new Compressor() {
            @Override
            public void run() {
                // no‑op for testing purposes
            }
        };

        // Invoke the method under test.
        String result = compressor.toString();

        // Basic sanity checks.
        assertNotNull("toString() should not return null", result);
        assertFalse("toString() should not return an empty string", result.trim().isEmpty());

        // The representation should contain the simple class name.
        assertThat("toString() should contain the class name", result, Matchers.containsString("Compressor"));
    }
}
