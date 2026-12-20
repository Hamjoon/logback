package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_5_SBTest {

    /**
     * Verify that {@link PatternLayoutEncoderBase#isOutputPatternAsPresentationHeader()}
     * correctly reflects the value of the {@code outputPatternAsHeader} flag.
     */
    @Test
    public void testIsOutputPatternAsPresentationHeader() {
        // Create an anonymous concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // No-op for this test
            }

            @Override
            public void stop() {
                // No-op for this test
            }

            @Override
            public Layout<Object> getLayout() {
                return null; // Not needed for this test
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false",
                encoder.isOutputPatternAsPresentationHeader());

        // Set the flag to true and verify the getter reflects the change
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setter",
                encoder.isOutputPatternAsPresentationHeader());

        // Set the flag back to false and verify again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after resetting",
                encoder.isOutputPatternAsPresentationHeader());
    }
}
