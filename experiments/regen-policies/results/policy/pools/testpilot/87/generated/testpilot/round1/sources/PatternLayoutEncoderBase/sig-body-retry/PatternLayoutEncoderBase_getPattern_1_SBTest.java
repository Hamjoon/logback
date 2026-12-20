package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test that {@link PatternLayoutEncoderBase#getPattern()} correctly returns the
 * pattern that was set via {@link PatternLayoutEncoderBase#setPattern(String)}.
 *
 * The failure in the original test was caused by an incorrect generic type
 * argument for {@code PatternLayoutEncoderBase}. The abstract method
 * {@code buildLayout()} returns an instance of the generic type {@code E},
 * therefore the anonymous subclass must declare a concrete layout class (e.g.
 * {@link PatternLayout}) rather than {@code Layout<?>}. Using the proper type
 * eliminates the compilation error.
 */
public class PatternLayoutEncoderBase_getPattern_1_SBTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<PatternLayout> encoder = new PatternLayoutEncoderBase<PatternLayout>() {
            @Override
            protected PatternLayout buildLayout() {
                // The layout is not relevant for this test; a mock suffices.
                return Mockito.mock(PatternLayout.class);
            }
        };

        // Verify the default state (no pattern set yet)
        assertNull("Pattern should be null before it is set", encoder.getPattern());

        // Set a pattern and verify that getPattern returns the same value
        String expectedPattern = "%msg%n";
        encoder.setPattern(expectedPattern);

        // Classic JUnit assertion
        assertEquals("getPattern should return the pattern that was set", expectedPattern, encoder.getPattern());

        // Hamcrest assertion for additional confidence
        assertThat("Hamcrest check of pattern", encoder.getPattern(), Matchers.is(expectedPattern));
    }
}
