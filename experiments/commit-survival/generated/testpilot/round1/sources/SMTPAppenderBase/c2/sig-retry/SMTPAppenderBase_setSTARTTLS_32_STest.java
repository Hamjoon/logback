package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.Evaluator;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSTARTTLS_32_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that provides
     * dummy values for the abstract methods. This allows us to instantiate the
     * class and test the STARTTLS flag without pulling in the full
     * {@code logback-classic} module.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "dummy-subject";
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
        public String getCc() {
            return null;
        }

        @Override
        public String getBcc() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Evaluator<Object> getEvaluator() {
            return null;
        }
    }

    @Test
    public void testSetSTARTTLS() {
        // Use the concrete dummy implementation provided above
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the STARTTLS flag should be false
        assertFalse("STARTTLS should be disabled by default", appender.isSTARTTLS());

        // Enable STARTTLS and verify the change is reflected
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be enabled after setSTARTTLS(true)", appender.isSTARTTLS());

        // Disable STARTTLS again and verify
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be disabled after setSTARTTLS(false)", appender.isSTARTTLS());
    }
}
