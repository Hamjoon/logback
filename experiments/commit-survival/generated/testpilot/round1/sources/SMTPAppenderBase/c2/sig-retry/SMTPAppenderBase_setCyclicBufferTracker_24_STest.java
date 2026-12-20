package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCyclicBufferTracker_24_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        // Required abstract method from SMTPAppenderBase
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // Ensure the layout has a context; SMTPAppenderBase provides getContext()
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetCyclicBufferTracker() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the protected field via reflection
        Field trackerField = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        trackerField.setAccessible(true);

        // Initially the tracker should be null
        assertNull("Tracker should be null before setting", trackerField.get(appender));

        // Set a mock tracker and verify it is stored
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = (CyclicBufferTracker<Object>) Mockito.mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(mockTracker);
        assertSame("Tracker should be the mock instance after setting", mockTracker, trackerField.get(appender));

        // Setting null should clear the field
        appender.setCyclicBufferTracker(null);
        assertNull("Tracker should be null after setting null", trackerField.get(appender));
    }
}
