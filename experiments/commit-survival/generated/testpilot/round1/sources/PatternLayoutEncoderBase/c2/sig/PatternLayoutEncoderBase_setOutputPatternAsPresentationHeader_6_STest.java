package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PatternLayoutEncoderBase#setOutputPatternAsPresentationHeader(boolean)}.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_STest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase} required for testing.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<String> {
        @Override
        public void start() {
            // no‑op for this test
        }

        @Override
        public void stop() {
            // no‑op for this test
        }

        @Override
        public void setLayout(Layout<String> layout) {
            super.setLayout(layout);
        }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() throws Exception {
        TestEncoder encoder = new TestEncoder();

        // Access the private field that stores the flag
        Field flagField = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        flagField.setAccessible(true);

        // Default value should be false
        assertFalse("Default flag should be false", (Boolean) flagField.get(encoder));

        // Set to true and verify
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Flag should be true after setting to true", (Boolean) flagField.get(encoder));

        // Set back to false and verify
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Flag should be false after setting to false", (Boolean) flagField.get(encoder));
    }
}
