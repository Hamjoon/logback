package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;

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

        // mock the delegate ServerSocketFactory
        ServerSocketFactory delegateFactory = Mockito.mock(ServerSocketFactory.class);
        SSLServerSocket mockedSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegateFactory.createServerSocket(port, backlog, address))
               .thenReturn(mockedSslSocket);

        // mock the SSL parameters object that will receive the configure call
        SSLParameters mockedParameters = Mockito.mock(SSLParameters.class);

        // create the factory under test and inject the mocks via reflection
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        java.lang.reflect.Field delegateField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegateFactory);

        java.lang.reflect.Field parametersField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockedParameters);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        ServerSocket resultSocket = factory.createServerSocket(port, backlog, address);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // the returned socket must be the one produced by the delegate
        assertSame("Factory should return the delegate's SSLServerSocket",
                mockedSslSocket, resultSocket);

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
    }
}
