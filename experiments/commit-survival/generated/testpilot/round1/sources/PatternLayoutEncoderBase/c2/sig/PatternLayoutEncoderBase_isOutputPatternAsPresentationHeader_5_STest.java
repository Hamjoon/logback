package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsPresentationHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_5_STest {

    @Test
    public void testIsOutputPatternAsPresentationHeader() {
        // Create a real‑method mock of the abstract class so that we can invoke its concrete methods.
        @SuppressWarnings("unchecked")
        PatternLayoutEncoderBase<Object> encoder =
                (PatternLayoutEncoderBase<Object>) Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the flag should be false.
        assertFalse("Default outputPatternAsPresentationHeader should be false",
                encoder.isOutputPatternAsPresentationHeader());

        // Set the flag to true and verify the getter reflects the change.
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("After setting, outputPatternAsPresentationHeader should be true",
                encoder.isOutputPatternAsPresentationHeader());

        // Reset to false and verify again.
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("After resetting, outputPatternAsPresentationHeader should be false",
                encoder.isOutputPatternAsPresentationHeader());
    }
}
