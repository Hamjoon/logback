package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link PatternLayoutEncoderBase#getPattern()}.
 */
public class PatternLayoutEncoderBase_getPattern_1_SBTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * required for instantiation.
     */
    private static class DummyEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        protected Layout<Object> createLayout() {
            // The layout is not used in this test; a simple mock suffices.
            return Mockito.mock(Layout.class);
        }
    }

    @Test
    public void testGetPattern() {
        DummyEncoder encoder = new DummyEncoder();

        // Initially the pattern should be null.
        assertNull("Pattern should be null before it is set", encoder.getPattern());

        // Set a pattern and verify that getPattern returns the same value.
        String expectedPattern = "%msg%n";
        encoder.setPattern(expectedPattern);
        assertEquals("getPattern should return the pattern that was set", expectedPattern, encoder.getPattern());

        // Changing the pattern should be reflected as well.
        String newPattern = "%date %-5level %logger{36} - %msg%n";
        encoder.setPattern(newPattern);
        assertEquals("getPattern should reflect the most recent pattern", newPattern, encoder.getPattern());
    }
}
