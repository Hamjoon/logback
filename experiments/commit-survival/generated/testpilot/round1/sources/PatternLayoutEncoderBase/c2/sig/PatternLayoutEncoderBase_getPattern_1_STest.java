package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_getPattern_1_STest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete instance of the abstract class
        PatternLayoutEncoderBase<Layout<?>> encoder = new PatternLayoutEncoderBase<Layout<?>>() {
            @Override
            public void start() {
                // no‑op for this test
            }

            @Override
            public void stop() {
                // no‑op for this test
            }
        };

        // Verify the default state (no pattern set)
        assertNull("Pattern should be null before it is set", encoder.getPattern());

        // Set a pattern and verify that getPattern returns the same value
        String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger{36} - %msg%n";
        encoder.setPattern(expectedPattern);
        assertEquals("getPattern should return the pattern that was set", expectedPattern, encoder.getPattern());
    }
}
