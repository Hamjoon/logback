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

    /** Simple event that carries a discriminating value. */
    private static final class TestEvent {
        final String discriminatingValue;

        TestEvent(String discriminatingValue) {
            this.discriminatingValue = discriminatingValue;
        }
    }

    /** Minimal concrete implementation of {@link SiftingAppenderBase} for testing. */
    private static class TestSiftingAppender extends SiftingAppenderBase<TestEvent> {

        /** Discriminator that extracts the value from {@link TestEvent}. */
        @Override
        public Discriminator<TestEvent> getDiscriminator() {
            return new Discriminator<TestEvent>() {
                @Override
                public String getDiscriminatingValue(TestEvent event) {
                    return event.discriminatingValue;
                }

                @Override
                public void start() {
                    // no‑op
                }

                @Override
                public void stop() {
                    // no‑op
                }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public String getKey() {
                    // the name of the discriminating property – arbitrary for the test
                    return "testKey";
                }
            };
        }

        /** Build a very simple no‑op appender. */
        @Override
        protected Appender<TestEvent> buildAppender(String discriminatingValue) {
            return new AppenderBase<TestEvent>() {
                @Override
                protected void append(TestEvent eventObject) {
                    // no‑op – we only care about creation/eviction logic
                }
            };
        }

        /** Required by newer Logback versions – for this test an event never marks end‑of‑life. */
        @Override
        protected boolean eventMarksEndOfLife(TestEvent event) {
            return false;
        }
    }

    @Test
    public void testSetMaxAppenderCount() throws Exception {
        TestSiftingAppender appender = new TestSiftingAppender();

        // default maxAppenderCount is 0 (no limit)
        assertEquals(0, appender.getMaxAppenderCount());

        // set a limit of 2 and verify the setter works
        appender.setMaxAppenderCount(2);
        assertEquals(2, appender.getMaxAppenderCount());

        // feed three distinct events – the third should evict the first
        appender.doAppend(new TestEvent("a"));
        appender.doAppend(new TestEvent("b"));
        appender.doAppend(new TestEvent("c"));

        // inspect the private appenderTracker map via reflection
        Field trackerField = SiftingAppenderBase.class.getDeclaredField("appenderTracker");
        trackerField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Appender<TestEvent>> tracker =
                (Map<String, Appender<TestEvent>>) trackerField.get(appender);

        // only the two most recent discriminating values should remain
        assertEquals(2, tracker.size());
        assertTrue(tracker.containsKey("b"));
        assertTrue(tracker.containsKey("c"));
        assertFalse(tracker.containsKey("a"));
    }
}
