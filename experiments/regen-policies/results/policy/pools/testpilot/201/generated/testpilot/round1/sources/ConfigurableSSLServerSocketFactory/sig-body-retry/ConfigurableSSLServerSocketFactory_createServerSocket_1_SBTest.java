package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException, NoSuchFieldException, IllegalAccessException {
        // ----- arrange -------------------------------------------------------
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getLoopbackAddress();

        // mock the delegate SSLServerSocketFactory
        SSLServerSocketFactory delegate = Mockito.mock(SSLServerSocketFactory.class);
        // mock the SSLParametersConfiguration (the Logback class that performs configuration)
        SSLParametersConfiguration parameters = Mockito.mock(SSLParametersConfiguration.class);
        // mock the SSLServerSocket that the delegate will return
        SSLServerSocket sslSocket = Mockito.mock(SSLServerSocket.class);

        // delegate should return the mocked SSLServerSocket
        Mockito.when(delegate.createServerSocket(port, backlog, address)).thenReturn(sslSocket);

        // create the factory instance with the mocked collaborators
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(parameters, delegate);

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
        // (the wrapper stores the real socket in a private field named "socket")
        java.lang.reflect.Field socketField = SSLConfigurableServerSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object underlying = socketField.get(configuredSocket);
        assertThat("Configured wrapper must contain the original SSLServerSocket",
                underlying, sameInstance(sslSocket));
    }
}
