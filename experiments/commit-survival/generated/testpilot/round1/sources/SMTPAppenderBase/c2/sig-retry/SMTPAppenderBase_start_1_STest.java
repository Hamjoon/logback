package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        // The abstract method that must be implemented; not needed for this test,
        // so we simply return null.
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Mock the required collaborators
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);

        // Create the appender and inject the mocks
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        // (optional) set a dummy host so that start() does not complain about missing host
        appender.setSMTPHost("localhost");

        // Verify that before start the appender is not started and the tracker is null
        assertFalse(appender.isStarted());
        Field trackerField = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        trackerField.setAccessible(true);
        assertNull(trackerField.get(appender));

        // Invoke the method under test
        appender.start();

        // After start the appender should be marked as started
        assertTrue(appender.isStarted());

        // The cyclic buffer tracker should have been created automatically
        Object tracker = trackerField.get(appender);
        assertNotNull(tracker);
        assertTrue(tracker instanceof CyclicBufferTracker);
    }
}
