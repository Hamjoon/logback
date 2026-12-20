package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_STest {

    /**
     * Verifies that {@link SMTPAppenderBase#start()} correctly initializes the appender
     * when all mandatory properties are supplied. The test checks that the appender
     * reports itself as started and that the internal {@code cyclicBufferTracker}
     * is created.
     */
    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock layout – only the content type is consulted during start()
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = (Layout<ILoggingEvent>) Mockito.mock(Layout.class);
        Mockito.when(layout.getContentType()).thenReturn("text/plain");

        // Mock evaluator – start() will invoke start() on the evaluator
        @SuppressWarnings("unchecked")
        EventEvaluator<ILoggingEvent> evaluator = (EventEvaluator<ILoggingEvent>) Mockito.mock(EventEvaluator.class);
        Mockito.doNothing().when(evaluator).start();

        // Concrete implementation of the abstract SMTPAppenderBase
        TestSMTPAppender appender = new TestSMTPAppender();

        // Supply all required configuration
        appender.setSMTPHost("localhost");
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        appender.setSubject("Test mail");
        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        // Use a small buffer size to keep the test lightweight
        appender.setBufferSize(10);

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert ---------------------------------------------------------
        // The appender should be marked as started
        assertTrue("Appender should be started when all required fields are set", appender.isStarted());

        // The internal cyclic buffer tracker must have been created
        Field trackerField = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        trackerField.setAccessible(true);
        Object tracker = trackerField.get(appender);
        assertNotNull("CyclicBufferTracker should be initialised by start()", tracker);

        // The tracker should hold a buffer of the size we configured
        Field bufferField = tracker.getClass().getDeclaredField("cb");
        bufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> buffer = (CyclicBuffer<ILoggingEvent>) bufferField.get(tracker);
        assertEquals("CyclicBuffer should have the configured size", 10, buffer.getMaxSize());

        // Verify that the evaluator's start() method was invoked
        Mockito.verify(evaluator, Mockito.times(1)).start();
    }

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        @Override
        protected void append(ILoggingEvent eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        protected void sendBuffer(CyclicBuffer<ILoggingEvent> cb) {
            // No‑op – not needed for this test
        }

        @Override
        protected String getSubjectStr(ILoggingEvent event) {
            // Simple deterministic subject for the test
            return getSubject();
        }
    }
}
