package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link PatternLayoutEncoderBase#getPattern()}.
 * <p>
 * The test creates a real‑method mock of the abstract {@code PatternLayoutEncoderBase}
 * class, sets a pattern via the public {@code setPattern(String)} method and verifies
 * that {@code getPattern()} returns the same value. It also checks the default state
 * (no pattern set) returns {@code null}.
 * </p>
 */
public class PatternLayoutEncoderBase_getPattern_1_STest {

    @Test
    public void testGetPattern() {
        // Create a mock that calls real methods for non‑stubbed invocations.
        @SuppressWarnings("unchecked")
        PatternLayoutEncoderBase<Layout<?>> encoder =
                Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the pattern should be null.
        assertNull("Pattern should be null before it is set", encoder.getPattern());

        // Set a pattern and verify that getPattern returns the same value.
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        encoder.setPattern(expectedPattern);
        assertEquals("Pattern returned by getPattern() does not match the value set via setPattern()",
                     expectedPattern, encoder.getPattern());

        // Change the pattern to another value and verify again.
        String anotherPattern = "%msg%n";
        encoder.setPattern(anotherPattern);
        assertEquals("Pattern should reflect the most recent value set", anotherPattern, encoder.getPattern());
    }
}
