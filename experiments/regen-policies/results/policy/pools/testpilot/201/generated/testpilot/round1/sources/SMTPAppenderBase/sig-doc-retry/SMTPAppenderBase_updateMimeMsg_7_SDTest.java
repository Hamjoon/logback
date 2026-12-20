package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for the protected {@code updateMimeMsg} hook in {@link SMTPAppenderBase}.
 * The default implementation does nothing, therefore invoking it with a {@code null}
 * {@code MimeMessage} should not throw any exception.
 */
public class SMTPAppenderBase_updateMimeMsg_7_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that simply
     * returns dummy values for the abstract configuration methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "DummySubject";
        }

        @Override
        public String getFrom() {
            return "dummy-from@example.com";
        }

        @Override
        public String getTo() {
            return "dummy-to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        /**
         * The base class requires a concrete {@code PatternLayoutBase} for the
         * {@code to} address pattern.  This simple implementation just returns the
         * supplied pattern unchanged.
         */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            PatternLayoutBase<Object> pl = new PatternLayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return pattern;
                }
            };
            pl.start();
            return pl;
        }

        // expose the protected method for testing
        public void callUpdateMimeMsg(Object mimeMsg,
                                      CyclicBuffer<Object> cb,
                                      Object lastEvent) {
            // The real method expects a {@code javax.mail.internet.MimeMessage},
            // but passing {@code null} is sufficient for the default no‑op
            // implementation.
            super.updateMimeMsg(null, cb, lastEvent);
        }
    }

    @Test
    public void testUpdateMimeMsgDoesNotThrow() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a CyclicBuffer containing a single mock logging event
        // --------------------------------------------------------------------
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(2);
        Object mockEvent = Mockito.mock(Object.class);
        buffer.add(mockEvent);

        // --------------------------------------------------------------------
        // Create the concrete appender and initialise it
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // a layout is required for the appender to be in a usable state,
        // but the default implementation of updateMimeMsg does not use it.
        Layout<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return event.toString();
            }
        };
        layout.start();
        appender.setLayout(layout);
        appender.start(); // satisfy internal checks

        // --------------------------------------------------------------------
        // Invoke the protected hook with a {@code null} MimeMessage.
        // The default implementation should simply return without error.
        // --------------------------------------------------------------------
        appender.callUpdateMimeMsg(null, buffer, mockEvent);

        // If we reach this point, no exception was thrown – the test passes.
        assertTrue("updateMimeMsg should complete without throwing", true);
    }
}
