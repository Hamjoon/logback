package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_isOutputPatternAsHeader_3_SBTest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Layout<?>> encoder = new PatternLayoutEncoderBase<Layout<?>>() {
            // The layout is not needed for this test, so we return null.
            // No @Override annotation to avoid a compile‑time mismatch with the generic signature.
            protected Layout<?> createLayout() {
                return null;
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set the flag to true and verify the getter reflects the change
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true", encoder.isOutputPatternAsHeader());

        // Set the flag back to false and verify again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false", encoder.isOutputPatternAsHeader());
    }
}
