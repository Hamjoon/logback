package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_isOutputPatternAsHeader_3_SBTest {

    /**
     * Verifies that {@link PatternLayoutEncoderBase#isOutputPatternAsHeader()}
     * reflects the value set via {@link PatternLayoutEncoderBase#setOutputPatternAsHeader(boolean)}.
     * The test checks the default (should be {@code false}) and a non‑default value.
     */
    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a minimal concrete instance of the abstract class.
        PatternLayoutEncoderBase<Layout<?>> encoder = new PatternLayoutEncoderBase<Layout<?>>() {
            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }
        };

        // 1. Default state – the flag should be false.
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // 2. Set the flag to true and verify the getter reflects the change.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setter", encoder.isOutputPatternAsHeader());

        // 3. Set the flag back to false and verify again.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after resetting", encoder.isOutputPatternAsHeader());
    }
}
