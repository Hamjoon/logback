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
        // -----------------------------------------------------------------
        // Mock collaborators
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // -----------------------------------------------------------------
        // Concrete instance of the abstract class – we must implement the
        // single abstract method makeNewToPatternLayout(String) that the
        // real SMTPAppenderBase declares.
        // -----------------------------------------------------------------
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // The real implementation creates a PatternLayout; for the
                // purpose of this unit test we can simply return the mocked
                // layout (or null – the method is not used by start()).
                return mockLayout;
            }
        };

        // -----------------------------------------------------------------
        // Configure the appender with the minimal required properties.
        // Some setters are not present in this version of the library,
        // therefore we set the fields directly via reflection.
        // -----------------------------------------------------------------
        // smtpHost
        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        smtpHostField.set(appender, "localhost");

        // from
        Field fromField = SMTPAppenderBase.class.getDeclaredField("from");
        fromField.setAccessible(true);
        fromField.set(appender, "test@example.com");

        // to (the list of recipients)
        Field toField = SMTPAppenderBase.class.getDeclaredField("to");
        toField.setAccessible(true);
        toField.set(appender, "dest@example.com");

        // layout and evaluator – these have public setters in the class
        appender.setLayout(mockLayout);
        appender.setEvaluator(mockEvaluator);

        // -----------------------------------------------------------------
        // Exercise the method under test
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Verify that the layout and evaluator were started
        // -----------------------------------------------------------------
        Mockito.verify(mockLayout).start();
        Mockito.verify(mockEvaluator).start();

        // -----------------------------------------------------------------
        // The appender should now be started
        // -----------------------------------------------------------------
        assertTrue("Appender should be started", appender.isStarted());

        // -----------------------------------------------------------------
        // The cyclic buffer tracker must have been created
        // -----------------------------------------------------------------
        Field trackerField = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        trackerField.setAccessible(true);
        Object tracker = trackerField.get(appender);
        assertNotNull("CyclicBufferTracker should be initialized", tracker);
    }
}
