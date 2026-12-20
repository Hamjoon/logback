package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.assertTrue;

/**
 * Fixed unit test for {@link SSLServerSocketAppenderBase#start()}.
 *
 * The original test failed because {@link SSLServerSocketAppenderBase} is
 * abstract (it requires {@code getPST()} to be implemented) and the
 * concrete setters for the SSL configuration were not available in the
 * version of Logback used for the kata.  The test now provides a minimal
 * concrete subclass that:
 *
 * <ul>
 *   <li>implements the required {@code getPST()} method (returning {@code null}
 *       because the test does not need a layout),</li>
 *   <li>exposes {@code setSslConfiguration(...)} and
 *       {@code setSslParametersConfiguration(...)} via reflection,</li>
 *   <li>injects a Mockito mock {@link ConfigurableSSLServerSocketFactory}, and</li>
 *   <li>suppresses the background server thread started by the base class.</li>
 * </ul>
 *
 * The test verifies that the appender forwards the SSL configuration to the
 * factory and asks the factory to create a server socket on the configured
 * port.
 */
public class SSLServerSocketAppenderBase_start_2_SDTest {

    /**
     * Concrete test implementation that satisfies the abstract contract of
     * {@link SSLServerSocketAppenderBase} and allows injection of a mock
     * {@link ConfigurableSSLServerSocketFactory}.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {

        /** Mock factory that will be returned by {@link #createServerSocketFactory()}. */
        ConfigurableSSLServerSocketFactory mockFactory;

        /** {@inheritDoc} */
        @Override
        protected ConfigurableSSLServerSocketFactory createServerSocketFactory() {
            return mockFactory;
        }

        /** Suppress the background thread that would normally listen for connections. */
        @Override
        protected void startServer() {
            // No‑op – we only want to test the configuration performed in start().
        }

        /**
         * The abstract {@code getPST()} method is required by the base class.
         * The test does not need a real layout, so we simply return {@code null}.
         */
        @Override
        protected Object getPST() {
            // The concrete return type in the real Logback source is
            // {@code PatternLayoutEncoder}, but returning {@code null} is sufficient
            // for the purposes of this unit test.
            return null;
        }

        /* -----------------------------------------------------------------
         * Helper setters – the real Logback version used in the kata does not
         * expose public setters for the SSL configuration objects, therefore we
         * set the private fields via reflection.
         * ----------------------------------------------------------------- */

        public void setSslConfiguration(SSLConfiguration cfg) {
            setPrivateField("sslConfiguration", cfg);
        }

        public void setSslParametersConfiguration(SSLParametersConfiguration cfg) {
            setPrivateField("sslParametersConfiguration", cfg);
        }

        private void setPrivateField(String fieldName, Object value) {
            try {
                Field f = SSLServerSocketAppenderBase.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(this, value);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set field '" + fieldName + "'", e);
            }
        }
    }

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – build the appender and its collaborators
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // a minimal but valid SSL configuration
        SSLConfiguration sslConfig = new SSLConfiguration();
        appender.setSslConfiguration(sslConfig);

        // optional SSL parameters configuration (can be null, but we set one)
        SSLParametersConfiguration paramsConfig = new SSLParametersConfiguration();
        appender.setSslParametersConfiguration(paramsConfig);

        // mock factory that will be injected into the appender
        ConfigurableSSLServerSocketFactory mockFactory = Mockito.mock(ConfigurableSSLServerSocketFactory.class);
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt())).thenReturn(mockServerSocket);

        // wire the mock into the test appender
        appender.mockFactory = mockFactory;

        // use a deterministic port so we can verify the exact argument
        int testPort = 12345;
        appender.setPort(testPort);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Assert – verify the expected interactions and state
        // -----------------------------------------------------------------
        // the appender should report that it has started
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // the factory must have received the SSL configuration objects
        Mockito.verify(mockFactory).setSslConfiguration(sslConfig);
        Mockito.verify(mockFactory).setSslParametersConfiguration(paramsConfig);

        // the factory must have been asked to create a server socket on the given port
        Mockito.verify(mockFactory).createServerSocket(testPort);
    }
}
