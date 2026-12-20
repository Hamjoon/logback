package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#start()}.
 */
public class SMTPAppenderBase_start_1_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that
     * provides a no‑op {@code sendBuffer} implementation and supplies the
     * required abstract {@code makeNew*PatternLayout} methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /** No‑op implementation – we only test {@code start()}. */
        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // nothing to do for this test
        }

        /** Required abstract method – returns a dummy {@link PatternLayoutBase}. */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            // a very small concrete PatternLayoutBase implementation
            PatternLayoutBase<Object> pl = new PatternLayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return pattern; // just return the pattern itself
                }
            };
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        /** Required abstract method – returns a dummy {@link PatternLayoutBase}. */
        @Override
        protected PatternLayoutBase<Object> makeNewSubjectPatternLayout(String pattern) {
            PatternLayoutBase<Object> pl = new PatternLayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return pattern;
                }
            };
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        /* -----------------------------------------------------------------
         * The original {@code SMTPAppenderBase} provides public setters for
         * the mandatory fields, but older versions of the library do not.
         * To keep the test compatible with all versions we expose the
         * setters here explicitly.
         * ----------------------------------------------------------------- */
        public void setFrom(String from) {
            this.from = from;
        }

        public void setTo(String to) {
            this.to = to;
        }

        public void setSMTPHost(String host) {
            this.smtpHost = host;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. Appender correctly starts when all mandatory
        //    properties are supplied.
        // -------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        // mock layout – only the content type is queried during start()
        @SuppressWarnings("unchecked")
        Layout<Object> layout = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(layout.getContentType()).thenReturn("text/plain");
        appender.setLayout(layout);

        // mock evaluator – not used by start() but required to be non‑null
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        appender.setEvaluator(evaluator);

        // required SMTP configuration
        appender.setFrom("from@example.com");
        appender.setTo("to@example.com");
        appender.setSMTPHost("localhost");
        appender.setSubject("Test subject");

        // invoke start()
        appender.start();

        // the appender should be marked as started
        assertTrue("Appender should be started when all required fields are set",
                appender.isStarted());

        // -------------------------------------------------
        // 2. Appender must NOT start when a mandatory field
        //    (layout) is missing.
        // -------------------------------------------------
        TestSMTPAppender appenderMissingLayout = new TestSMTPAppender();
        appenderMissingLayout.setContext(new ContextBase());
        appenderMissingLayout.setEvaluator(evaluator);
        appenderMissingLayout.setFrom("from@example.com");
        appenderMissingLayout.setTo("to@example.com");
        appenderMissingLayout.setSMTPHost("localhost");
        appenderMissingLayout.setSubject("Test subject");

        // deliberately do NOT set a layout
        appenderMissingLayout.start();

        // the appender should refuse to start
        assertFalse("Appender should NOT be started when layout is missing",
                appenderMissingLayout.isStarted());
    }
}
