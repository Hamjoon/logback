package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_getPattern_1_SBTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Layout<?>> encoder = new PatternLayoutEncoderBase<Layout<?>>() {
            @Override
            public void start() {
                // no‑op for this test
            }

            @Override
            public void stop() {
                // no‑op for this test
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        // By default the pattern should be null
        assertNull("Pattern should be null before it is set", encoder.getPattern());

        // Set a pattern and verify that getPattern returns the same value
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        encoder.setPattern(expectedPattern);
        assertEquals("getPattern should return the pattern that was set", expectedPattern, encoder.getPattern());

        // Change the pattern to another value and verify again
        String anotherPattern = "%msg%n";
        encoder.setPattern(anotherPattern);
        assertEquals("getPattern should reflect the most recent pattern set", anotherPattern, encoder.getPattern());
    }
}
