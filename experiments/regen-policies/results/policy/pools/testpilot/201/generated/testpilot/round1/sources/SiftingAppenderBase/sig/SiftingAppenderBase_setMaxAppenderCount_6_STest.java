package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setMaxAppenderCount_6_STest {

    // Minimal concrete implementation of SiftingAppenderBase for testing purposes
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        public Discriminator<Object> getDiscriminator() {
            // A dummy discriminator that never discriminates (returns null)
            return new Discriminator<Object>() {
                @Override
                public String getDiscriminatingValue(Object event) {
                    return null;
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Simple no‑op appender
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        // Expose the protected getOrCreateAppender for the test
        public Appender<Object> getOrCreate(String discriminatingValue) {
            return super.getOrCreateAppender(discriminatingValue);
        }
    }

    @Test
    public void testSetMaxAppenderCount() throws Exception {
        TestSiftingAppender appender = new TestSiftingAppender();

        // Verify the default value (should be 0)
        assertEquals(0, appender.getMaxAppenderCount());

        // Set a new max count and verify the setter worked
        appender.setMaxAppenderCount(2);
        assertEquals(2, appender.getMaxAppenderCount());

        // Create three distinct appenders; the third should cause the first to be evicted
        appender.getOrCreate("a");
        appender.getOrCreate("b");
        appender.getOrCreate("c");

        // Access the private appenderTracker field to inspect its contents
        Field trackerField = SiftingAppenderBase.class.getDeclaredField("appenderTracker");
        trackerField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> tracker = (Map<String, Appender<Object>>) trackerField.get(appender);

        // The tracker should contain only the two most recent appenders
        assertEquals(2, tracker.size());
        assertTrue(tracker.containsKey("b"));
        assertTrue(tracker.containsKey("c"));
        assertFalse(tracker.containsKey("a"));
    }
}
