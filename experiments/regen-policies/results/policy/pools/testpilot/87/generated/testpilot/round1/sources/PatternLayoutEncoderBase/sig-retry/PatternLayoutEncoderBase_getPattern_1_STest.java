package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#getPattern()}.
 */
public class PatternLayoutEncoderBase_getPattern_1_STest {

    @Test
    public void testGetPattern() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            protected Layout<Object> buildLayout() {
                // Return a mock Layout – its behaviour is irrelevant for this test.
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
                return mockLayout;
            }
        };

        // Initially the pattern should be null.
        assertNull("Pattern should be null before it is set", encoder.getPattern());

        // Set a pattern and verify that getPattern returns the same value.
        String expectedPattern = "%msg%n";
        encoder.setPattern(expectedPattern);
        assertEquals("getPattern should return the pattern that was set", expectedPattern, encoder.getPattern());

        // The value should stay the same after the encoder is started.
        encoder.start();
        assertEquals("Pattern must remain unchanged after start()", expectedPattern, encoder.getPattern());

        // Clean up.
        encoder.stop();
    }
}
