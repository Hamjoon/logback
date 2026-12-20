package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * The method should log a deprecation warning and set the {@code outputPatternAsHeader}
 * flag accordingly.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SBDTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase} that
     * records warnings emitted via {@code addWarn}.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        private final StringBuilder warnLog = new StringBuilder();

        @Override
        public void start() {
            // No‑op for this test
        }

        @Override
        public void stop() {
            // No‑op for this test
        }

        @Override
        public void addWarn(String msg) {
            // Capture the warning instead of delegating to the real ContextAwareBase
            warnLog.append(msg);
        }

        // ContextAware defines addError(String,Throwable); provide a no‑op implementation
        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for the test
        }

        public String getWarnLog() {
            return warnLog.toString();
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // Required by the abstract superclass; not used in this test
            super.setLayout(layout);
        }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() throws Exception {
        // Arrange: create encoder with a dummy layout
        TestEncoder encoder = new TestEncoder();
        encoder.setLayout(new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public String getContentType() {
                return "text/plain";
            }
        });

        // Act: invoke the deprecated method
        encoder.setOutputPatternAsPresentationHeader(true);

        // Assert 1: a deprecation warning was logged
        String warn = encoder.getWarnLog();
        assertNotNull("Warning log should not be null", warn);
        assertTrue("Warning should mention deprecation",
                warn.contains("[outputPatternAsPresentationHeader] property is deprecated"));

        // Assert 2: the internal flag was set to true
        Field flagField = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        flagField.setAccessible(true);
        boolean flagValue = (Boolean) flagField.get(encoder);
        assertTrue("outputPatternAsHeader should be true after setter call", flagValue);
    }
}
