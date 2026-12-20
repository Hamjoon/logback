package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_STest {

    /**
     * Minimal concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * that provides the required abstract methods so the test can instantiate it.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected ConfigurableSSLServerSocketFactory getServerSocketFactory() {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        protected void startServer() {
            // No‑op for the test.
        }

        @Override
        protected void stopServer() {
            // No‑op for the test.
        }

        @Override
        protected ProtocolServerThread getPST() {
            // Not needed for this test – return null.
            return null;
        }
    }

    @Test
    public void testGetSsl() {
        // Create the appender instance.
        TestAppender appender = new TestAppender();

        // 1. Verify that the default SSLConfiguration is non‑null.
        SSLConfiguration defaultSsl = appender.getSsl();
        assertNotNull("The default SSLConfiguration returned by getSsl() must not be null", defaultSsl);

        // 2. Replace the SSLConfiguration with a custom instance.
        SSLConfiguration customSsl = new SSLConfiguration();
        appender.setSsl(customSsl);

        // 3. Verify that getSsl() now returns the custom instance.
        SSLConfiguration retrievedSsl = appender.getSsl();
        assertSame("getSsl() should return the SSLConfiguration set via setSsl()", customSsl, retrievedSsl);
    }
}
