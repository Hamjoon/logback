package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for testing the {@code start()} method.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the start‑up behaviour.
        }
    }

    @Test
    public void testStart() {
        // Arrange – create a concrete appender and a simple SSL configuration.
        TestAppender appender = new TestAppender();
        appender.setName("TEST-APPENDER");

        SSLConfiguration sslConfig = new SSLConfiguration();
        // The default configuration is sufficient for the purpose of this unit test;
        // we only need to verify that the configuration object is propagated correctly.
        appender.setSslConfiguration(sslConfig);

        // Act – invoke the method under test.
        appender.start();

        // Assert – the appender must be marked as started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // The server socket factory must have been created.
        ConfigurableSSLServerSocketFactory factory = appender.serverSocketFactory;
        assertNotNull("ServerSocketFactory should be instantiated", factory);

        // The factory must hold the same SSL configuration that we supplied.
        assertSame("Factory must contain the supplied SSLConfiguration",
                sslConfig, factory.getSslConfiguration());
    }
}
