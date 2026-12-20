package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SBDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that provides
     * no‑op implementations of the abstract methods so that we can instantiate it
     * and test the {@code getPort()} accessor.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        /**
         * The version of {@code AbstractServerSocketAppender} used in the test
         * suite declares an additional abstract method {@code getPST()}.  The
         * concrete implementation is irrelevant for the {@code getPort()} test,
         * so we simply provide a trivial implementation.
         */
        @Override
        protected int getPST() {
            // no‑op implementation – return a dummy value
            return 0;
        }
    }

    @Test
    public void testGetPort() {
        TestAppender appender = new TestAppender();

        // Verify default port (should be 0 as defined in the superclass)
        int defaultPort = appender.getPort();
        assertEquals(0, defaultPort);

        // Set a custom port and verify that getPort returns the same value
        int expectedPort = 54321;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, appender.getPort());
    }
}
