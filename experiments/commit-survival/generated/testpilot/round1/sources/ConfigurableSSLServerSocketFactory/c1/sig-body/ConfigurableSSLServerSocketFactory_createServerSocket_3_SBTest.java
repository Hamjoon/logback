package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // ----- arrange -------------------------------------------------------
        final int port = 12345;

        // mock the delegate ServerSocketFactory
        SSLServerSocketFactory delegate = Mockito.mock(SSLServerSocketFactory.class);

        // mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegate.createServerSocket(port)).thenReturn(mockSslSocket);

        // mock the SSLParameters (the class used by ConfigurableSSLServerSocketFactory)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // create the factory under test – the real class has a constructor that
        // accepts the delegate and the parameters.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // ----- act -----------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port);

        // ----- assert --------------------------------------------------------
        // the returned socket must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate",
                mockSslSocket, result);

        // the delegate must have been called exactly once with the given port
        Mockito.verify(delegate, Mockito.times(1)).createServerSocket(port);

        // the parameters.configure method must have been invoked once with a
        // SSLConfigurableServerSocket that wraps the mockSslSocket.
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableServerSocket captured = captor.getValue();
        // the captured wrapper should hold the same underlying SSLServerSocket
        assertThat("The wrapper should contain the socket returned by the delegate",
                captured.getSocket(), sameInstance(mockSslSocket));
    }
}
