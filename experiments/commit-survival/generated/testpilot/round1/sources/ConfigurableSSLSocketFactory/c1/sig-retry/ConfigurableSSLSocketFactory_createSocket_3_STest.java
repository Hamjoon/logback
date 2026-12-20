package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests the {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)} method.
 * The test injects a mocked {@link SSLContext} that returns a mocked {@link SSLSocketFactory},
 * which in turn returns a mocked {@link Socket}. The test verifies that the socket returned
 * by {@code ConfigurableSSLSocketFactory} is exactly the mocked socket and that the underlying
 * {@code SSLSocketFactory#createSocket} method is invoked with the expected arguments.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_STest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, ReflectiveOperationException {
        // Arrange – test data
        final String host = "example.com";
        final int port = 443;
        final InetAddress localHost = InetAddress.getByName("127.0.0.1");
        final int localPort = 0;

        // Mock the low‑level socket that we expect to be returned
        Socket mockSocket = Mockito.mock(Socket.class);

        // Mock the SSLSocketFactory that will produce the mock socket
        SSLSocketFactory mockSslSocketFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockSslSocketFactory.createSocket(host, port, localHost, localPort))
               .thenReturn(mockSocket);

        // Mock the SSLContext to return the mocked SSLSocketFactory
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockSslSocketFactory);

        // Mock the SSLParametersConfiguration required by the constructor
        SSLParametersConfiguration mockParametersConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the ConfigurableSSLSocketFactory under test.
        // The constructor requires an SSLParametersConfiguration and a fallback SSLSocketFactory.
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(
                mockParametersConfig,
                mockSslSocketFactory   // fallback – not used because we inject the SSLContext below
        );

        // Inject the mocked SSLContext – ConfigurableSSLSocketFactory does not expose a public setter,
        // so we set the private field via reflection.
        Field sslContextField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockSslContext);

        // Act – invoke the method under test
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // Assert – the returned socket must be the mock we prepared
        assertSame("The socket returned by createSocket should be the mock socket", mockSocket, result);

        // Verify that the underlying SSLSocketFactory was called exactly once with the same arguments
        Mockito.verify(mockSslSocketFactory, Mockito.times(1))
               .createSocket(host, port, localHost, localPort);
    }
}
