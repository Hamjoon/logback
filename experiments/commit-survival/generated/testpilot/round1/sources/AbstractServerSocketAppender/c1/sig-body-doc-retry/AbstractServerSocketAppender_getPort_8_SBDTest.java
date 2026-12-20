package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.net.ServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link AbstractServerSocketAppender#getPort()}.
 *
 * The concrete {@code TestServerSocketAppender} supplies no‑op implementations for all
 * abstract members of {@link AbstractServerSocketAppender}, including the mysterious
 * {@code getPST()} method that the abstract class declares.
 */
public class AbstractServerSocketAppender_getPort_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code getPort()} method.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        // ---------------------------------------------------------------------
        // AbstractServerSocketAppender abstract members
        // ---------------------------------------------------------------------

        @Override
        protected void startServer() {
            // no‑op – not needed for this test
        }

        @Override
        protected void stopServer() {
            // no‑op – not needed for this test
        }

        /**
         * The original Logback source declares an abstract {@code getPST()} method.
         * Its exact purpose is irrelevant for this unit test, therefore we simply
         * return {@code null}. The return type is {@link ServerSocket} in the
         * current Logback versions.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }

        // ---------------------------------------------------------------------
        // AppenderBase abstract member
        // ---------------------------------------------------------------------

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testGetPort() {
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // Set a known port value using the public setter (inherited from AbstractServerSocketAppender)
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that getPort() returns the value that was set
        assertEquals(
                "The port returned by getPort() should match the value set via setPort()",
                expectedPort,
                appender.getPort()
        );
    }
}
