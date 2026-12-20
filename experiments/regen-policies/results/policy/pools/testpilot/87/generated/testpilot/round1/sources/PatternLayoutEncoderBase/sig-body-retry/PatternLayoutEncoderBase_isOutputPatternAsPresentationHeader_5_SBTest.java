package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsPresentationHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_5_SBTest {

    @Test
    public void testIsOutputPatternAsPresentationHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            protected Layout<Object> createLayout() {
                // Return a dummy Layout mock – its behaviour is irrelevant for this test.
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
                return mockLayout;
            }
        };

        // By default the flag should be false (the default value defined in the class).
        assertFalse("Default value should be false", encoder.isOutputPatternAsPresentationHeader());

        // Turn the flag on via the public setter and verify the getter reflects the change.
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Setter should enable the flag", encoder.isOutputPatternAsPresentationHeader());

        // Turn the flag off again and verify.
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Setter should disable the flag", encoder.isOutputPatternAsPresentationHeader());
    }
}
