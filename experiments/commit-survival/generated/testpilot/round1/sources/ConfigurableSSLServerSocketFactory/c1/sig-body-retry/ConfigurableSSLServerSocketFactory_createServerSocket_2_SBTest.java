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

        // assert that the returned socket is a configurable wrapper
        assertTrue("Factory should return a configurable wrapper",
                result instanceof SSLConfigurableServerSocket);
        SSLConfigurableServerSocket wrapper = (SSLConfigurableServerSocket) result;

        // the wrapper must contain the same underlying SSLServerSocket supplied by the delegate
        assertSame("Wrapper must contain the delegate SSLServerSocket",
                mockedSslSocket, wrapper.getServerSocket());

        // verify that the delegate was called with the correct arguments
        Mockito.verify(delegate, Mockito.times(1))
                .createServerSocket(port, backlog);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableServerSocket configuredSocket = captor.getValue();
        // the configurable wrapper passed to the parameters must hold the same underlying socket
        assertThat("Configured wrapper must contain the delegate socket",
                configuredSocket.getServerSocket(), sameInstance(mockedSslSocket));
    }
}
