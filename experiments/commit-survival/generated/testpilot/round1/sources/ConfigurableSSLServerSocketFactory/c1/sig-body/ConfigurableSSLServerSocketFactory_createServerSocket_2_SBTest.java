package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // arrange
        int port = 12345;
        int backlog = 50;

        // mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = Mockito.mock(ServerSocketFactory.class);
        SSLServerSocket mockedSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegate.createServerSocket(port, backlog)).thenReturn(mockedSslSocket);

        // mock the SSLParameters (the object that performs the configuration)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // create the factory under test
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // act
        ServerSocket result = factory.createServerSocket(port, backlog);

        // assert that the socket returned is exactly the one supplied by the delegate
        assertSame("Factory should return the socket produced by the delegate",
                mockedSslSocket, result);

        // verify that the delegate was called with the correct arguments
        Mockito.verify(delegate, Mockito.times(1))
                .createServerSocket(port, backlog);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableServerSocket configuredSocket = captor.getValue();
        // the configurable wrapper must hold the same underlying SSLServerSocket
        assertThat("Configured wrapper must contain the delegate socket",
                configuredSocket.getServerSocket(), sameInstance(mockedSslSocket));
    }
}
