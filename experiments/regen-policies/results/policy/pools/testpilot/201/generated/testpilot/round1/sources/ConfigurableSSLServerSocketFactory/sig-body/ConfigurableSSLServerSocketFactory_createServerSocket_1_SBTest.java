package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;
import java.net.InetAddress;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // ----- arrange -------------------------------------------------------
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getLoopbackAddress();

        // mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = Mockito.mock(ServerSocketFactory.class);
        // mock the SSLParameters (the Logback class that performs configuration)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);
        // mock the SSLServerSocket that the delegate will return
        SSLServerSocket sslSocket = Mockito.mock(SSLServerSocket.class);

        // delegate should return the mocked SSLServerSocket
        Mockito.when(delegate.createServerSocket(port, backlog, address)).thenReturn(sslSocket);

        // create the factory instance and inject the mocks via reflection
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // the fields in ConfigurableSSLServerSocketFactory are private; set them reflectively
        try {
            java.lang.reflect.Field delegateField = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("delegate");
            delegateField.setAccessible(true);
            delegateField.set(factory, delegate);

            java.lang.reflect.Field parametersField = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("parameters");
            parametersField.setAccessible(true);
            parametersField.set(factory, parameters);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to inject mocks into ConfigurableSSLServerSocketFactory: " + e);
        }

        // ----- act -----------------------------------------------------------
        SSLServerSocket result = (SSLServerSocket) factory.createServerSocket(port, backlog, address);

        // ----- assert ---------------------------------------------------------
        // the socket returned by the factory must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate", sslSocket, result);

        // verify that the delegate was called exactly once with the supplied arguments
        Mockito.verify(delegate, Mockito.times(1))
                .createServerSocket(port, backlog, address);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableServerSocket configuredSocket = captor.getValue();
        // the configurable wrapper must hold the same underlying SSLServerSocket
        assertThat("Configured wrapper must contain the original SSLServerSocket",
                configuredSocket.getSocket(), sameInstance(sslSocket));
    }
}
