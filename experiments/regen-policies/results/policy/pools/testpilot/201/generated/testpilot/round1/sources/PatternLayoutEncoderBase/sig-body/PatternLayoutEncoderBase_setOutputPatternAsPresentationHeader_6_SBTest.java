package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * The test verifies that:
 * <ul>
 *   <li>The method sets the internal {@code outputPatternAsHeader} flag.</li>
 *   <li>A deprecation warning is emitted via {@code addWarn(String)}.</li>
 * </ul>
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SBTest {

    /**
     * Concrete test implementation that captures warnings emitted by {@code addWarn}.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        String warnedMessage = null;

        @Override
        protected void addWarn(String msg) {
            // Capture the warning instead of delegating to the real logger.
            this.warnedMessage = msg;
        }

        // Minimal required implementations – they are not used in this test.
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public Layout<Object> getLayout() { return null; }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() throws Exception {
        TestEncoder encoder = new TestEncoder();

        // Verify the default value of the flag (should be false).
        Field flagField = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        flagField.setAccessible(true);
        assertFalse("Default outputPatternAsHeader should be false", (boolean) flagField.get(encoder));

        // Invoke the deprecated setter.
        encoder.setOutputPatternAsPresentationHeader(true);

        // The internal flag must now be true.
        assertTrue("outputPatternAsHeader should be true after setter", (boolean) flagField.get(encoder));

        // A deprecation warning must have been recorded.
        assertNotNull("A warning message should have been emitted", encoder.warnedMessage);
        assertTrue("Warning should mention deprecation",
                encoder.warnedMessage.contains("[outputPatternAsPresentationHeader] property is deprecated"));
        assertTrue("Warning should suggest the new option",
                encoder.warnedMessage.contains("Please use [outputPatternAsHeader] option instead."));
    }
}
