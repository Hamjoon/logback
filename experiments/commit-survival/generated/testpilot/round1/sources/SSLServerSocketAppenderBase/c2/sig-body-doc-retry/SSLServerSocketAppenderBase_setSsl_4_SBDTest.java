package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;

import static org.junit.Assert.*;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 */
public class SSLServerSocketAppenderBase_setSsl_4_SBDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * so that we can instantiate it for testing.
     */
    private static class DummyAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void startServer() throws Exception {
            // No‑op for test
        }

        @Override
        protected void stopServer() throws Exception {
            // No‑op for test
        }

        /**
         * The {@code AbstractServerSocketAppender} (the superclass of
         * {@code SSLServerSocketAppenderBase}) declares an abstract {@code getPST()}
         * method.  For the purpose of this test we can simply return {@code null}
         * because the method is never used.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }
    }

    @Test
    public void testSetSsl() {
        DummyAppender appender = new DummyAppender();

        // Initially the SSL configuration should be null
        assertNull("SSL configuration should be null before setting", appender.getSsl());

        // Set a mock SSLConfiguration and verify it is stored
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockConfig);
        assertSame("SSL configuration should be the same instance that was set", mockConfig, appender.getSsl());

        // Setting null should clear the configuration
        appender.setSsl(null);
        assertNull("SSL configuration should be null after setting null", appender.getSsl());
    }
}
