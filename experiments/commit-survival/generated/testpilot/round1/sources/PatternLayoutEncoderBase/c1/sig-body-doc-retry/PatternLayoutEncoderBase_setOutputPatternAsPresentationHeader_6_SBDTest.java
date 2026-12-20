package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method of
 * {@link PatternLayoutEncoderBase}. The method should:
 * <ul>
 *   <li>log a deprecation warning via {@code addWarn}</li>
 *   <li>set the internal {@code outputPatternAsHeader} flag</li>
 * </ul>
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SBDTest {

    /**
     * Concrete encoder used only for testing. It records the last warning message
     * passed to {@code addWarn} so that the test can assert on it.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        private String lastWarnMessage = null;

        @Override
        public void addWarn(String msg) {
            // capture the warning instead of delegating to the real ContextAwareBase implementation
            this.lastWarnMessage = msg;
        }

        String getLastWarnMessage() {
            return lastWarnMessage;
        }

        @Override
        public void start() {
            // No‑op: we do not need the full start‑up logic for this test.
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            super.setLayout(layout);
        }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Arrange: create a minimal layout and the test encoder
        Layout<Object> dummyLayout = new Layout<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public void start() {}

            @Override
            public void stop() {}

            @Override
            public boolean isStarted() { return true; }

            @Override
            public void setContext(Context context) {}

            @Override
            public Context getContext() { return null; }

            @Override
            public void addStatus(Status status) {}

            @Override
            public void addInfo(String msg) {}

            @Override
            public void addInfo(String msg, Throwable ex) {}

            @Override
            public void addWarn(String msg) {}

            @Override
            public void addWarn(String msg, Throwable ex) {}

            @Override
            public void addError(String msg) {}

            @Override
            public void addError(String msg, Throwable ex) {}

            @Override
            public String getContentType() {
                return null;
            }
        };

        TestEncoder encoder = new TestEncoder();
        encoder.setLayout(dummyLayout);

        // Act: invoke the deprecated method
        encoder.setOutputPatternAsPresentationHeader(true);

        // Assert: a deprecation warning was recorded
        String warn = encoder.getLastWarnMessage();
        assertNotNull("Expected a warning message to be logged", warn);
        assertThat(warn, Matchers.containsString("[outputPatternAsPresentationHeader] property is deprecated"));

        // Assert: the internal flag was set correctly
        assertTrue("outputPatternAsHeader flag should be true after calling the deprecated setter",
                encoder.isOutputPatternAsHeader());
    }
}
