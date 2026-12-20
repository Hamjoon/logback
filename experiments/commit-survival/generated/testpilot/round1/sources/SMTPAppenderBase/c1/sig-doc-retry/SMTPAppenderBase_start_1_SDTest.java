package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#start()}.
 */
public class SMTPAppenderBase_start_1_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke {@code start()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubjectStr(Object event) {
            // Simple deterministic subject – not used by the start() logic.
            return "Test Subject";
        }

        @Override
        protected String getContentType() {
            // Content type required by the base class.
            return "text/plain";
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String toPattern) {
            // For the purpose of the test we can return a very simple Layout
            // that just returns the supplied pattern string.
            LayoutBase<Object> layout = new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return toPattern;
                }
            };
            layout.start();
            return layout;
        }
    }

    @Test
    public void testStart() {
        // --------------------------------------------------------------------
        // 1. Successful start when all mandatory properties are supplied.
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // Mock a Layout – the real implementation is not needed for start().
        @SuppressWarnings("unchecked")
        Layout<Object> layout = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(layout.getContentType()).thenReturn("text/plain");
        // The layout's start() method is called by SMTPAppenderBase.start().
        Mockito.doNothing().when(layout).start();

        // Mock an EventEvaluator – also not exercised by start().
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.doNothing().when(evaluator).start();

        // Configure the appender with the minimal required fields.
        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        appender.setSMTPHost("localhost");
        appender.setFrom("from@example.com");
        appender.addTo("to@example.com");
        appender.setSubject("Test mail");

        // Invoke start() and verify that the appender reports being started.
        appender.start();
        assertTrue("Appender should be started when all required properties are set", appender.isStarted());

        // --------------------------------------------------------------------
        // 2. Failure to start when a mandatory property (e.g., 'from') is missing.
        // --------------------------------------------------------------------
        TestSMTPAppender brokenAppender = new TestSMTPAppender();

        // Re‑use the same mocked collaborators.
        brokenAppender.setLayout(layout);
        brokenAppender.setEvaluator(evaluator);
        brokenAppender.setSMTPHost("localhost");
        // Intentionally omit setFrom(...)
        brokenAppender.addTo("to@example.com");
        brokenAppender.setSubject("Test mail");

        brokenAppender.start();
        assertFalse("Appender should NOT be started when the 'from' address is missing",
                brokenAppender.isStarted());
    }
}
