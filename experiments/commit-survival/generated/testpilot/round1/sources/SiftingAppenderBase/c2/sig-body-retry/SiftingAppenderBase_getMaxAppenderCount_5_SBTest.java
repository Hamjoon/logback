package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getMaxAppenderCount_5_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise the {@code getMaxAppenderCount()} / {@code setMaxAppenderCount(int)}
     * methods.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) {
            // Return a no‑op appender; its behaviour is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test we never consider an event to mark the end of life.
            return false;
        }
    }

    @Test
    public void testGetMaxAppenderCount() {
        DummySiftingAppender appender = new DummySiftingAppender();

        // By default Logback sets maxAppenderCount to 0 (meaning “no limit”).
        // Verify the default value.
        assertEquals("Default maxAppenderCount should be 0", 0, appender.getMaxAppenderCount());

        // Change the value and verify the getter reflects the change.
        appender.setMaxAppenderCount(7);
        assertEquals("maxAppenderCount should reflect the value set via setter", 7, appender.getMaxAppenderCount());

        // Edge case: setting to a negative number should be accepted (the class does not guard against it)
        // and the getter should return the same negative value.
        appender.setMaxAppenderCount(-3);
        assertEquals("maxAppenderCount should return the negative value that was set", -3, appender.getMaxAppenderCount());
    }
}
