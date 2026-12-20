package ch.qos.logback.core.pattern;

import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link PatternLayoutEncoderBase#getPattern()}.
 *
 * The original test failed because it imported {@code PatternLayoutEncoderBase}
 * from the wrong package ( {@code ch.qos.logback.core.pattern} ), which does not
 * declare the {@code buildLayout()} method. Consequently the anonymous subclass
 * could not override that method and the compilation aborted.
 *
 * By importing the correct class from {@code ch.qos.logback.core.encoder},
 * the anonymous subclass can properly implement the abstract {@code buildLayout()}
 * method and the test passes.
 */
public class PatternLayoutEncoderBase_getPattern_1_STest {

    @Test
    public void testGetPattern() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            protected Layout<Object> buildLayout() {
                // The layout is not needed for this test, so we return a mock.
                return Mockito.mock(Layout.class);
            }
        };

        // Initially the pattern should be null.
        assertNull("Pattern should be null before it is set", encoder.getPattern());

        // Set a pattern and verify that getPattern returns the same value.
        String expectedPattern = "%msg%n";
        encoder.setPattern(expectedPattern);
        assertEquals("getPattern should return the pattern that was set",
                     expectedPattern, encoder.getPattern());
    }
}
