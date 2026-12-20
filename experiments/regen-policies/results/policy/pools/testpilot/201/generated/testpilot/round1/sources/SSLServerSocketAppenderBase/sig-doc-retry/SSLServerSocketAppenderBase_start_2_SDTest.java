package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_SDTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock ServerSocketFactory that returns a mock
        // ServerSocket. This prevents any real network activity when the
        // superclass start() method tries to bind a socket.
        // -----------------------------------------------------------------
        ConfigurableSSLServerSocketFactory mockFactory = Mockito.mock(ConfigurableSSLServerSocketFactory.class);
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt())).thenReturn(mockSocket);

        // -----------------------------------------------------------------
        // Create a concrete subclass of the abstract SSLServerSocketAppenderBase.
        // The subclass supplies the mocked factory via the protected
        // createServerSocketFactory() hook.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender(mockFactory);
        appender.setPort(12345);                                 // any valid port
        appender.setSslConfiguration(new SSLConfiguration());   // minimal (default) config
        appender.setSslParametersConfiguration(new SSLParametersConfiguration());

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Assert – the appender should be started and the server‑socket
        // factory field must contain the mock we supplied.
        // -----------------------------------------------------------------
        assertTrue("Appender should be started", appender.isStarted());

        Field factoryField = SSLServerSocketAppenderBase.class.getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object actualFactory = factoryField.get(appender);
        assertSame("ServerSocketFactory should be the mock instance", mockFactory, actualFactory);
    }

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}.
     * It only overrides the factory‑creation hook so that the test can inject
     * a mock {@link ConfigurableSSLServerSocketFactory}.
     *
     * The concrete class {@link SSLServerSocketAppender} already implements all
     * abstract members of {@link SSLServerSocketAppenderBase}, so we simply
     * extend it and inject the mock factory.
     */
    private static class TestAppender extends SSLServerSocketAppender<Object> {
        private final ConfigurableSSLServerSocketFactory injectedFactory;

        TestAppender(ConfigurableSSLServerSocketFactory factory) {
            this.injectedFactory = factory;
        }

        @Override
        protected ConfigurableSSLServerSocketFactory createServerSocketFactory() {
            // The base class uses this method to obtain the factory; we return the mock.
            return injectedFactory;
        }
    }
}
