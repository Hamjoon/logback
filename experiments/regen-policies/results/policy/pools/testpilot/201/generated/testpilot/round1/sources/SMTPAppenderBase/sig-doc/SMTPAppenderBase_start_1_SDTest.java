package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_SDTest {

    @Test
    public void testStart() throws Exception {
        // Mock collaborators
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // Concrete instance of the abstract class
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }
        };

        // Configure the appender with the minimal required properties
        appender.setLayout(mockLayout);
        appender.setEvaluator(mockEvaluator);
        appender.setSmtpHost("localhost");
        appender.setFrom("test@example.com");
        appender.setTo("dest@example.com");

        // Exercise the method under test
        appender.start();

        // Verify that the layout and evaluator were started
        Mockito.verify(mockLayout).start();
        Mockito.verify(mockEvaluator).start();

        // The appender should now be started
        assertTrue("Appender should be started", appender.isStarted());

        // The cyclic buffer tracker must have been created
        Field trackerField = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        trackerField.setAccessible(true);
        Object tracker = trackerField.get(appender);
        assertNotNull("CyclicBufferTracker should be initialized", tracker);
    }
}
