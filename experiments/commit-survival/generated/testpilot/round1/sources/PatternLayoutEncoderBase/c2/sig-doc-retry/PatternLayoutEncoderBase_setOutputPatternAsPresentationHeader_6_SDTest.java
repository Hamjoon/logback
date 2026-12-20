package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SDTest {

    /**
     * Minimal concrete subclass of {@link PatternLayoutEncoderBase} required for testing.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        // A dummy layout – not used in this test but required by the abstract contract.
        private final Layout<Object> dummyLayout = new Layout<Object>() {
            @Override
            public String doLayout(Object event) {
                return null;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public String getContentType() {
                // Return a generic content type; the actual value is irrelevant for this test.
                return "text/plain";
            }
        };

        @Override
        public Layout<Object> getLayout() {
            return dummyLayout;
        }

        @Override
        public void start() {
            // No‑op for this test.
        }

        @Override
        public void stop() {
            // No‑op for this test.
        }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        TestEncoder encoder = new TestEncoder();

        // By default the flag should be false.
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Setting the deprecated method to true must flip the internal flag.
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting presentation header to true",
                encoder.isOutputPatternAsHeader());

        // Setting it back to false must clear the flag.
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting presentation header to false",
                encoder.isOutputPatternAsHeader());
    }
}
