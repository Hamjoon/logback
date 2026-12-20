package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getMaxAppenderCount_5_SBTest {

    @Test
    public void testGetMaxAppenderCount() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        TestSiftingAppender appender = new TestSiftingAppender();

        // Verify the default value (the field is initialised to 0)
        assertEquals("Default maxAppenderCount should be 0", 0, appender.getMaxAppenderCount());

        // Change the value via the public setter and verify the getter reflects it
        appender.setMaxAppenderCount(7);
        assertEquals("maxAppenderCount should reflect the value set via setter", 7, appender.getMaxAppenderCount());

        // Change it again to another value
        appender.setMaxAppenderCount(1);
        assertEquals("maxAppenderCount should be updated when setter is called again", 1, appender.getMaxAppenderCount());
    }

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     * The discriminator and built appenders are not used in this test, so they return
     * simple stub values.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(Object event) {
            // Return a no‑op appender; its behaviour is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        public Discriminator<Object> getDiscriminator() {
            // Not needed for this test; return null.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test, events do not mark the end of life.
            return false;
        }
    }
}
