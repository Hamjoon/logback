package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_STest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // no‑op for this test
            }

            @Override
            public void stop() {
                // no‑op for this test
            }
        };

        // Verify the default value is false
        assertFalse(encoder.isOutputPatternAsHeader());

        // Set to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader());

        // Set back to false and verify again
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader());
    }
}
