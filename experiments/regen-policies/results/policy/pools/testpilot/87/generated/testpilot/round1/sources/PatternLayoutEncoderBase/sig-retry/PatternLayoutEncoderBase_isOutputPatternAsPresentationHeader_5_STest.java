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
        // Create a concrete instance of the abstract class using an anonymous subclass.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public Layout<Object> getLayout() {
                // The layout is not used by the method under test, so a simple mock is sufficient.
                @SuppressWarnings("unchecked")
                Layout<Object> layout = (Layout<Object>) Mockito.mock(Layout.class);
                return layout;
            }
        };

        // By default the flag should be false.
        assertFalse("Default outputPatternAsPresentationHeader should be false",
                encoder.isOutputPatternAsPresentationHeader());

        // After setting it to true, the getter must reflect the change.
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("outputPatternAsPresentationHeader should be true after setting true",
                encoder.isOutputPatternAsPresentationHeader());

        // Setting it back to false should be reflected as well.
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("outputPatternAsPresentationHeader should be false after setting false",
                encoder.isOutputPatternAsPresentationHeader());
    }
}
