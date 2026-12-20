package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_5_SBTest {

    // Minimal concrete subclass of the abstract PatternLayoutEncoderBase
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        public Layout<Object> getLayout() {
            // not needed for this test
            return null;
        }
    }

    @Test
    public void testIsOutputPatternAsPresentationHeader() {
        TestEncoder encoder = new TestEncoder();

        // By default the flag should be false
        assertFalse("Default outputPatternAsPresentationHeader should be false",
                encoder.isOutputPatternAsPresentationHeader());

        // Enable the flag via the public setter
        encoder.setOutputPatternAsPresentationHeader(true);

        // Now the getter should reflect the change
        assertTrue("outputPatternAsPresentationHeader should be true after setter",
                encoder.isOutputPatternAsPresentationHeader());

        // Disable again to ensure the setter works both ways
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("outputPatternAsPresentationHeader should be false after resetting",
                encoder.isOutputPatternAsPresentationHeader());
    }
}
