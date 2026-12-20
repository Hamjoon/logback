package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        final int port = 12345;
        final int backlog = 50;
        final InetAddress address = InetAddress.getByName("127.0.0.1");

        // mock the delegate SSLServerSocketFactory
        SSLServerSocketFactory delegateFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockedSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegateFactory.createServerSocket(port, backlog, address))
               .thenReturn(mockedSslSocket);

        // mock the SSLParametersConfiguration that will receive the configure call
        SSLParametersConfiguration mockedParameters = Mockito.mock(SSLParametersConfiguration.class);

        // create the factory under test, injecting the mocks via the constructor
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockedParameters, delegateFactory);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        ServerSocket resultSocket = factory.createServerSocket(port, backlog, address);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // the returned socket must be the wrapper produced by the factory
        assertTrue("Factory should return an SSLConfigurableServerSocket",
                resultSocket instanceof SSLConfigurableServerSocket);

        // verify that the delegate's createServerSocket was called with the exact arguments
        Mockito.verify(delegateFactory, Mockito.times(1))
               .createServerSocket(port, backlog, address);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(mockedParameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableServerSocket configuredSocket = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableServerSocket", configuredSocket);

        // the wrapper must hold the same underlying SSLServerSocket that the delegate returned
        assertSame("The SSLConfigurableServerSocket must wrap the delegate's socket",
                mockedSslSocket, configuredSocket.getSocket());

        // and the wrapper returned by the factory must be the same instance we captured
        assertSame("Factory should return the same wrapper that was configured",
                configuredSocket, resultSocket);
    }
}
