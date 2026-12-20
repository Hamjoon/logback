package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for testing the {@code start()} method.
     *
     * The implementation:
     * <ul>
     *   <li>provides a no‑op {@link #append(Object)} implementation,</li>
     *   <li>implements the abstract {@code getPST()} method (returning {@code null}
     *       because the thread is not needed for this unit test),</li>
     *   <li>exposes the protected {@code setSslConfiguration(...)} method and the
     *       {@code serverSocketFactory} field via public wrappers so the test can
     *       interact with them.</li>
     * </ul>
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the start‑up behaviour.
        }

        /**
         * {@inheritDoc}
         * <p>
         * The concrete appender used in the test does not start a server thread,
         * therefore returning {@code null} is sufficient.
         * </p>
         */
        @Override
        protected ServerSocketAppenderBase.ServerThread getPST() {
            return null;
        }

        /** Expose the protected setter so the test can configure SSL. */
        @Override
        public void setSslConfiguration(SSLConfiguration sslConfiguration) {
            super.setSslConfiguration(sslConfiguration);
        }

        /** Expose the protected {@code serverSocketFactory} field. */
        public ConfigurableSSLServerSocketFactory getServerSocketFactory() {
            return this.serverSocketFactory;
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
        ConfigurableSSLServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull("ServerSocketFactory should be instantiated", factory);

        // The factory must hold the same SSL configuration that we supplied.
        assertSame("Factory must contain the supplied SSLConfiguration",
                sslConfig, factory.getSslConfiguration());
    }
}
