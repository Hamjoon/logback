package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_STest {

    /**
     * Simple concrete subclass of {@link PatternLayoutEncoderBase} so that we can
     * instantiate it and exercise the {@code setOutputPatternAsHeader} method.
     */
    private static class DummyEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public void start() {
            // No‑op for the purpose of this test
        }

        @Override
        public void stop() {
            // No‑op for the purpose of this test
        }

        @Override
        public Layout<Object> getLayout() {
            // The base class already provides a layout field; we simply return it.
            return super.getLayout();
        }
    }

    @Test
    public void testSetOutputPatternAsHeader() {
        DummyEncoder encoder = new DummyEncoder();

        // By default the flag should be false (the default in Logback)
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", encoder.isOutputPatternAsHeader());

        // Set back to false and verify again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", encoder.isOutputPatternAsHeader());
    }
}
