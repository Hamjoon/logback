package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.SocketFactory;
import javax.net.ssl.SSLSocket;

/* The classes below are part of the same Logback package. */
import ch.qos.logback.core.net.ssl.SSLParameters;
import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SBDTest {

    @Test
    public void testCreateSocket() throws IOException {
        // ----- arrange -------------------------------------------------------
        // mock the delegate SocketFactory
        SocketFactory delegate = mock(SocketFactory.class);

        // mock the SSLParameters (the type used by ConfigurableSSLSocketFactory)
        SSLParameters parameters = mock(SSLParameters.class);

        // the address/port we will ask the factory to connect to
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;

        // mock the SSLSocket that the delegate will return
        SSLSocket delegateSocket = mock(SSLSocket.class);
        when(delegate.createSocket(host, port)).thenReturn(delegateSocket);

        // create the factory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(delegate, parameters);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // ----- assert --------------------------------------------------------
        // the socket returned by the factory must be the same instance the delegate produced
        assertSame("Factory should return the delegate's socket", delegateSocket, result);
        assertTrue("Returned socket should be an SSLSocket", result instanceof SSLSocket);

        // the parameters object must have been asked to configure the socket wrapper
        verify(parameters, times(1)).configure(any(SSLConfigurableSocket.class));
    }
}
