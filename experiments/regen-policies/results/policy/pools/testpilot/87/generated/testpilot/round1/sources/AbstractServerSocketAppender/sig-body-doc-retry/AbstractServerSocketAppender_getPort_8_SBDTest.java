package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.net.ServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link AbstractServerSocketAppender#getPort()}.
 *
 * <p>The original test failed because {@link AbstractServerSocketAppender}
 * declares an additional abstract method {@code getPST()} that was not
 * implemented in the dummy subclass.  The dummy implementation below provides
 * no‑op bodies for all abstract methods, allowing the class to be instantiated
 * and the {@code setPort}/{@code getPort} logic to be exercised.</p>
 */
public class AbstractServerSocketAppender_getPort_8_SBDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that provides
     * no‑op implementations of the abstract server‑control methods. This allows
     * us to instantiate the class and exercise the {@code setPort}/{@code getPort}
     * functionality without needing a real network server.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        /**
         * The abstract {@code getPST()} method (PST = “Port Server Thread” in
         * Logback terminology) is not needed for this test, so we simply
         * return {@code null}.  The exact return type in Logback is
         * {@link ServerSocket}, therefore we match that signature.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }
    }

    @Test
    public void testGetPort() {
        DummyAppender appender = new DummyAppender();

        // Verify the default port is 0 (the value used by Logback when not configured)
        assertEquals("Default port should be 0 before configuration", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("getPort should return the port that was set via setPort()", expectedPort, appender.getPort());
    }
}
