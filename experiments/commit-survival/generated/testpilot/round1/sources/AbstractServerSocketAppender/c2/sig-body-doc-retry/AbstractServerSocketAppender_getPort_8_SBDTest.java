package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Test for {@link AbstractServerSocketAppender#getPort()}.
 *
 * The original test failed because {@link AbstractServerSocketAppender}
 * contains an additional abstract method {@code getPST()} that was not
 * implemented in the dummy concrete subclass.  This implementation provides
 * a no‑op version of that method (returning {@code null}) so the subclass
 * can be instantiated and the {@code getPort}/{@code setPort} behaviour can
 * be verified.
 */
public class AbstractServerSocketAppender_getPort_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code getPort()} method.
     */
    private static class DummyServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }

        @Override
        protected void postProcess(Object eventObject) {
            // no‑op
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        /**
         * {@code AbstractServerSocketAppender} declares an additional abstract
         * method {@code getPST()} (Protocol Server Thread).  For the purpose of
         * this test a simple stub returning {@code null} is sufficient.
         */
        @Override
        protected ProtocolServerThread getPST() {
            // No real server thread is needed for the port‑related test.
            return null;
        }
    }

    @Test
    public void testGetPort() {
        DummyServerSocketAppender appender = new DummyServerSocketAppender();

        // By default the port should be 0 (the value used by AbstractServerSocketAppender)
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("getPort should return the value set via setPort", expectedPort, appender.getPort());
    }
}
