package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 * The test verifies that the factory delegates the socket creation to the
 * {@link SSLContext}'s {@link SSLSocketFactory} and returns the socket produced
 * by that factory.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0; // let the OS pick a free port

        // Mock the SSLContext hierarchy
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);

        // Mock the additional constructor arguments required by ConfigurableSSLSocketFactory
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory dummyDelegateFactory = Mockito.mock(SSLSocketFactory.class);

        // Instance under test – use the constructor that requires the two arguments
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockParamsConfig, dummyDelegateFactory);

        // Inject the mocked SSLContext into the factory (the field is private)
        java.lang.reflect.Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // ----- assert --------------------------------------------------------
        // The socket returned must be the one supplied by the mocked factory
        assertSame("The socket returned by createSocket should be the mock socket", mockSocket, result);

        // Verify that the underlying SSLSocketFactory was invoked with the exact arguments
        Mockito.verify(mockFactory, Mockito.times(1))
                .createSocket(host, port, localHost, localPort);
    }
}
