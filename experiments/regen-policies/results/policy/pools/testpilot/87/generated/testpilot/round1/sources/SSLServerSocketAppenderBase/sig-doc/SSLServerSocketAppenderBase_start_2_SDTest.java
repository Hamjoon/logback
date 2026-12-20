package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;

import static org.junit.Assert.assertTrue;

/**
 * Unit test for {@link SSLServerSocketAppenderBase#start()}.
 *
 * The test creates a concrete subclass that overrides the factory‑creation
 * hook so that a Mockito mock can be injected.  The mock is then verified
 * to have received the expected configuration calls and to have been asked
 * to create a server socket on the port supplied to the appender.
 */
public class SSLServerSocketAppenderBase_start_2_SDTest {

    /**
     * Concrete test implementation that exposes the factory‑creation point
     * and suppresses the background server thread started by the base class.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {

        /** The mock factory that will be returned by {@link #createServerSocketFactory()}. */
        ConfigurableSSLServerSocketFactory mockFactory;

        /** Override the factory creation so the test can inject a mock. */
        @Override
        protected ConfigurableSSLServerSocketFactory createServerSocketFactory() {
            return mockFactory;
        }

        /** Suppress the thread that would normally listen for connections. */
        @Override
        protected void startServer() {
            // No‑op – we only want to test the configuration performed in start().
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
