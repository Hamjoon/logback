package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#stop()}.
 */
public class SMTPAppenderBase_stop_4_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} required for instantiation.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubject(Object event) {
            return "subject";
        }

        @Override
        protected String getFrom() {
            return "from@example.com";
        }

        @Override
        protected String getTo() {
            return "to@example.com";
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create the appender instance
        TestSMTPAppender appender = new TestSMTPAppender();

        // Mock the Layout – required for start()
        @SuppressWarnings("unchecked")
        Layout<Object> layoutMock = Mockito.mock(Layout.class);
        Mockito.when(layoutMock.isStarted()).thenReturn(true);
        appender.setLayout(layoutMock);

        // Mock the EventEvaluator – not used in stop() but required for start()
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluatorMock = Mockito.mock(EventEvaluator.class);
        appender.setEvaluator(evaluatorMock);

        // Mock the CyclicBufferTracker – the object we want to verify is stopped
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> trackerMock = Mockito.mock(CyclicBufferTracker.class);
        // Inject the mock via reflection (field is protected)
        Field trackerField = AppenderBase.class.getSuperclass()
                .getDeclaredField("cyclicBufferTracker");
        trackerField.setAccessible(true);
        trackerField.set(appender, trackerMock);

        // Start the appender so that isStarted() becomes true
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Invoke stop()
        appender.stop();

        // Verify that the cyclic buffer tracker was stopped exactly once
        Mockito.verify(trackerMock, Mockito.times(1)).stop();

        // Verify that the appender reports it is no longer started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
