package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_setMaxAppenderCount_6_SBTest {

    @Test
    public void testSetMaxAppenderCount() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        TestSiftingAppender appender = new TestSiftingAppender();

        // Verify the default value (the source code defines it as 0)
        assertEquals(0, appender.getMaxAppenderCount());

        // Change the max appender count and verify the change is reflected
        appender.setMaxAppenderCount(3);
        assertEquals(3, appender.getMaxAppenderCount());

        // Change it again to a different value
        appender.setMaxAppenderCount(10);
        assertEquals(10, appender.getMaxAppenderCount());
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} that
     * provides a no‑op {@code buildAppender} implementation and a
     * public accessor for the {@code maxAppenderCount} field.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // No‑op: we only need a concrete appender for the test.
                }
            };
        }

        /** Expose the protected {@code maxAppenderCount} field for verification. */
        public int getMaxAppenderCount() {
            return this.maxAppenderCount;
        }
    }
}
