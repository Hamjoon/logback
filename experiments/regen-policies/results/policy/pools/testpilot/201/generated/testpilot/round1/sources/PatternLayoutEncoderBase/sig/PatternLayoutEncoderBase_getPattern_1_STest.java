package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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
        assertEquals("getPattern should return the pattern that was set", expectedPattern, encoder.getPattern());
    }
}
