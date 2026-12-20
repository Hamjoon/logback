package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SMTPAppenderBase_stop_4_STest {

    @Test
    public void testStop() {
        // Mocks for the collaborators that SMTPAppenderBase should stop
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = mock(CyclicBufferTracker.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = mock(EventEvaluator.class);
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = mock(Layout.class);

        // Concrete instance of the abstract class
        TestSMTPAppender appender = new TestSMTPAppender();

        // Inject the mocks (fields are protected, test class is in the same package)
        appender.cyclicBufferTracker = mockTracker;
        appender.evaluator = mockEvaluator;
        appender.layout = mockLayout;

        // Start the appender so that it is in the started state
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop() – the method under test
        appender.stop();

        // Verify that stop() was delegated to the collaborators
        verify(mockTracker, times(1)).stop();
        verify(mockEvaluator, times(1)).stop();

        // The appender must report that it is no longer started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // Calling stop() again must be idempotent – no additional stop() calls on collaborators
        reset(mockTracker, mockEvaluator);
        appender.stop();
        verifyNoInteractions(mockTracker, mockEvaluator);
    }

    // Minimal concrete subclass of SMTPAppenderBase for testing purposes
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubject(Object event) {
            return null;
        }

        @Override
        protected String getBody(Object event) {
            return null;
        }

        @Override
        protected String getFrom() {
            return null;
        }

        @Override
        protected String getTo() {
            return null;
        }

        @Override
        protected String getSMTPHost() {
            return null;
        }
    }
}
