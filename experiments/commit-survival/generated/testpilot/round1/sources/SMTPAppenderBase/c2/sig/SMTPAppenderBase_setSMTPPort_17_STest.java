package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setSMTPPort(int)}.
 */
public class SMTPAppenderBase_setSMTPPort_17_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke the real {@code setSMTPPort} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testSetSMTPPort() {
        // Create a real instance (not a mock) of the concrete subclass.
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default port (Logback defaults to 25).
        int defaultPort = appender.getSMTPPort();
        assertEquals(25, defaultPort);

        // Change the SMTP port to a non‑standard value.
        int newPort = 587;
        appender.setSMTPPort(newPort);

        // The getter should now return the value we set.
        assertEquals(newPort, appender.getSMTPPort());

        // Setting the port to a different value should also be reflected.
        int anotherPort = 2525;
        appender.setSMTPPort(anotherPort);
        assertEquals(anotherPort, appender.getSMTPPort());

        // Edge case: setting a negative port – the method does not validate,
        // it simply stores the value, so the getter should return the same.
        int negativePort = -1;
        appender.setSMTPPort(negativePort);
        assertEquals(negativePort, appender.getSMTPPort());
    }
}
