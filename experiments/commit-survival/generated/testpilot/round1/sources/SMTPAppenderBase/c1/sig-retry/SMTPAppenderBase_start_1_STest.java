package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_STest {

    /**
     * A very small {@link ch.qos.logback.core.Layout} implementation that simply
     * returns the {@code toString()} representation of the supplied event.
     */
    private static class SimpleLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            return event == null ? "" : event.toString();
        }
    }

    @Test
    public void testStart() throws Exception {
        // ---------- successful start ----------
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                return "Test Subject";
            }
        };

        // minimal required configuration
        appender.setSMTPHost("localhost");
        appender.setFrom("from@example.com");
        appender.setTo("to@example.com");

        // a simple layout
        SimpleLayout layout = new SimpleLayout();
        layout.setContext(appender.getContext());
        layout.start();
        appender.setLayout(layout);

        // a dummy evaluator that always returns true
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.any())).thenReturn(true);
        appender.setEvaluator(evaluator);

        // start the appender
        appender.start();

        // it should be started
        assertTrue("Appender should be started when all required properties are set", appender.isStarted());

        // the cyclic buffer tracker must have been created
        Field trackerField = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        trackerField.setAccessible(true);
        Object tracker = trackerField.get(appender);
        assertNotNull("CyclicBufferTracker should be non‑null after successful start", tracker);
        // we cannot refer to the concrete class directly (it may be package‑private),
        // but we can assert that it is a CyclicBufferTracker by its simple name.
        assertEquals("CyclicBufferTracker", tracker.getClass().getSimpleName());

        // ---------- failure start (missing required 'to' address) ----------
        SMTPAppenderBase<Object> badAppender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                return "Test Subject";
            }
        };
        badAppender.setSMTPHost("localhost");
        badAppender.setFrom("from@example.com");
        // note: we deliberately do NOT set the 'to' address

        // reuse the same layout and evaluator
        badAppender.setLayout(layout);
        badAppender.setEvaluator(evaluator);

        // start the bad appender
        badAppender.start();

        // it must NOT be started because the 'to' address is missing
        assertFalse("Appender should NOT be started when required 'to' address is missing", badAppender.isStarted());

        // the cyclic buffer tracker must remain null
        Object badTracker = trackerField.get(badAppender);
        assertNull("CyclicBufferTracker should be null when start fails", badTracker);
    }
}
