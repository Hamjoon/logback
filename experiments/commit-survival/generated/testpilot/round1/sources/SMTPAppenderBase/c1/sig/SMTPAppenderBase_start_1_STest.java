package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // ---------- successful start ----------
        SMTPAppenderBase<ILoggingEvent> appender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            protected String makeSubject(ILoggingEvent event) {
                return "Test Subject";
            }
        };

        // minimal required configuration
        appender.setSMTPHost("localhost");
        appender.setFrom("from@example.com");
        appender.setTo("to@example.com");

        // a simple layout
        PatternLayout layout = new PatternLayout();
        layout.setPattern("%msg");
        layout.setContext(appender.getContext());
        layout.start();
        appender.setLayout(layout);

        // a dummy evaluator that always returns true
        @SuppressWarnings("unchecked")
        EventEvaluator<ILoggingEvent> evaluator = Mockito.mock(EventEvaluator.class);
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
        assertTrue(tracker instanceof CyclicBufferTracker);

        // ---------- failure start (missing required 'to' address) ----------
        SMTPAppenderBase<ILoggingEvent> badAppender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            protected String makeSubject(ILoggingEvent event) {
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
