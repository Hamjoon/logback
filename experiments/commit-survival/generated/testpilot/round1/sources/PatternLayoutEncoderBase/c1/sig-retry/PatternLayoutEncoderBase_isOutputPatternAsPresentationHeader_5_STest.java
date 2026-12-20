package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsPresentationHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_5_STest {

    @Test
    public void testIsOutputPatternAsPresentationHeader() {
        // Create a concrete instance of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            // No @Override here because the method signature may differ across Logback versions
            protected Layout<Object> buildLayout() {
                // Return a mock Layout – its behavior is irrelevant for this test
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
                return mockLayout;
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsPresentationHeader should be false",
                encoder.isOutputPatternAsPresentationHeader());

        // Enable the flag and verify the getter reflects the change
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("outputPatternAsPresentationHeader should be true after setting it",
                encoder.isOutputPatternAsPresentationHeader());

        // Disable again and verify
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("outputPatternAsPresentationHeader should be false after resetting it",
                encoder.isOutputPatternAsPresentationHeader());
    }
}
