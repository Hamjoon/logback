package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setPort_9_SBTest {

    /**
     * Concrete implementation of {@link AbstractSocketAppender} that exposes the
     * protected {@code port} field via a public getter. The abstract methods are
     * implemented with no‑op bodies because they are irrelevant for this test.
     */
    private static class ConcreteSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        /** Expose the protected {@code port} field for verification. */
        public int getPort() {
            return this.port;
        }
    }

    @Test
    public void testSetPort() {
        ConcreteSocketAppender appender = new ConcreteSocketAppender();

        // Verify default port (should be 0 as per AbstractSocketAppender's field initialization)
        assertEquals(0, appender.getPort());

        // Set a typical positive port number and verify
        int positivePort = 12345;
        appender.setPort(positivePort);
        assertEquals(positivePort, appender.getPort());

        // Set zero (allowed by the setter) and verify
        appender.setPort(0);
        assertEquals(0, appender.getPort());

        // Set a negative value (the setter does not validate) and verify
        int negativePort = -1;
        appender.setPort(negativePort);
        assertEquals(negativePort, appender.getPort());
    }
}
