package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SMTPAppenderBase_stop_4_STest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // Mocks for the collaborators that SMTPAppenderBase should stop
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = mock(CyclicBufferTracker.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = mock(EventEvaluator.class);
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = mock(Layout.class);

        // -----------------------------------------------------------------
        // Concrete instance of the abstract class
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // -----------------------------------------------------------------
        // Inject the mocks via reflection (the fields are private in recent
        // Logback versions)
        // -----------------------------------------------------------------
        setField(appender, "cyclicBufferTracker", mockTracker);
        setField(appender, "evaluator", mockEvaluator);
        setField(appender, "layout", mockLayout);

        // -----------------------------------------------------------------
        // Start the appender so that it is in the started state
        // -----------------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // -----------------------------------------------------------------
        // Invoke stop() – the method under test
        // -----------------------------------------------------------------
        appender.stop();

        // -----------------------------------------------------------------
        // Verify that stop() was delegated to the evaluator.
        // (CyclicBufferTracker does not expose a stop() method in the current
        //  Logback version, so we only verify the evaluator.)
        // -----------------------------------------------------------------
        verify(mockEvaluator, times(1)).stop();

        // -----------------------------------------------------------------
        // The appender must report that it is no longer started
        // -----------------------------------------------------------------
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // -----------------------------------------------------------------
        // Calling stop() again must be idempotent – no additional stop()
        // calls on collaborators
        // -----------------------------------------------------------------
        reset(mockEvaluator);
        appender.stop();
        verifyNoInteractions(mockEvaluator);
    }

    // -----------------------------------------------------------------
    // Helper to set private fields via reflection
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    // -----------------------------------------------------------------
    // Minimal concrete subclass of SMTPAppenderBase for testing purposes
    // -----------------------------------------------------------------
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject(Object event) {
            return null;
        }

        @Override
        public String getBody(Object event) {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String getTo() {
            return null;
        }

        @Override
        public String getSMTPHost() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // The concrete layout is irrelevant for this test; a mock suffices.
            return mock(Layout.class);
        }
    }
}
