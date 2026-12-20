package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_setMaxAppenderCount_6_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise {@code setMaxAppenderCount(int)}.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Return a no‑op appender; its behaviour is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test the lifecycle of an event does not matter.
            // Returning false indicates that the event does not signal the end of life
            // of a discriminated appender.
            return false;
        }
    }

    @Test
    public void testSetMaxAppenderCount() {
        DummySiftingAppender appender = new DummySiftingAppender();

        // The default value should be 0 (no limit).
        assertEquals("Default maxAppenderCount should be 0", 0, appender.getMaxAppenderCount());

        // Set a new limit and verify that the getter reflects the change.
        int newLimit = 7;
        appender.setMaxAppenderCount(newLimit);
        assertEquals("maxAppenderCount should be updated to the value passed to setMaxAppenderCount",
                     newLimit, appender.getMaxAppenderCount());
    }
}
