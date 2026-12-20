package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.SSLServerSocketAppenderBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 */
public class SSLServerSocketAppenderBase_setSsl_4_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * exposing the protected fields for verification.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {
        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        ConfigurableSSLServerSocketFactory getServerSocketFactory() {
            return this.serverSocketFactory;
        }

        SSLConfiguration getSslConfig() {
            return this.ssl;
        }
    }

    @Test
    public void testSetSsl() {
        TestAppender appender = new TestAppender();

        // initially there is no SSL configuration
        assertNull("ServerSocketFactory should be null before setSsl()", appender.getServerSocketFactory());
        assertNull("SSL configuration should be null before setSsl()", appender.getSslConfig());

        // set a non‑null SSLConfiguration and verify the factory is created
        SSLConfiguration cfg = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(cfg);
        assertNotNull("ServerSocketFactory must be created when SSLConfiguration is set", appender.getServerSocketFactory());
        assertSame("SSLConfiguration stored in appender must be the one supplied", cfg, appender.getSslConfig());

        // reset to null and verify the factory is cleared
        appender.setSsl(null);
        assertNull("ServerSocketFactory must be cleared when SSLConfiguration is set to null", appender.getServerSocketFactory());
        assertNull("SSL configuration must be cleared when set to null", appender.getSslConfig());
    }
}
