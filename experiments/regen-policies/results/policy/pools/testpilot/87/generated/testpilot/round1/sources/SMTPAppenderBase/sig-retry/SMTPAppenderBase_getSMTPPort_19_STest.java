package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SMTPAppenderBase#getSMTPPort()}.
 *
 * The original test used {@code ch.qos.logback.classic.net.SMTPAppender},
 * which is not available in the core module that is compiled for the kata.
 * To keep the test self‑contained we create a minimal concrete subclass of
 * {@link SMTPAppenderBase} that implements the abstract methods with dummy
 * values. This subclass is sufficient for exercising the {@code getSMTPPort}
 * and {@code setSMTPPort} methods.
 */
public class SMTPAppenderBase_getSMTPPort_19_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} used only
     * for testing the port getter/setter logic.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            // Not needed for this test
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            // Not needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not required for the port tests
        }
    }

    @Test
    public void testGetSMTPPort() {
        // Use the concrete TestSMTPAppender (which extends SMTPAppenderBase) to exercise the method.
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default Logback uses port 25 for SMTP.
        int defaultPort = appender.getSMTPPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port via the public setter and verify the getter reflects the change.
        int newPort = 587;
        appender.setSMTPPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort", newPort, appender.getSMTPPort());

        // Edge case: setting a non‑positive value should still be returned as‑is
        // (the class does not enforce validation in the getter).
        appender.setSMTPPort(0);
        assertEquals("SMTP port getter should return the exact value set, even if zero", 0, appender.getSMTPPort());
    }
}
