package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests the {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int)} method.
 * The test injects a mocked {@link SSLContext} that returns a mocked {@link SSLSocketFactory},
 * which in turn returns a mocked {@link Socket}. The test verifies that the socket returned
 * by {@code ConfigurableSSLSocketFactory} is exactly the one produced by the underlying
 * {@code SSLSocketFactory} and that the delegation occurs with the correct arguments.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock the low‑level socket that we expect to be returned.
        Socket mockedSocket = Mockito.mock(Socket.class);

        // Mock the SSLSocketFactory that will produce the mocked socket.
        SSLSocketFactory mockedSslSocketFactory = Mockito.mock(SSLSocketFactory.class);
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;
        Mockito.when(mockedSslSocketFactory.createSocket(host, port)).thenReturn(mockedSocket);

        // Mock the SSLContext to return the mocked SSLSocketFactory.
        SSLContext mockedSslContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockedSslContext.getSocketFactory()).thenReturn(mockedSslSocketFactory);

        // Mock the SSLParametersConfiguration required by the constructor.
        SSLParametersConfiguration mockedParamsConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create a real ConfigurableSSLSocketFactory instance using the constructor that
        // expects an SSLParametersConfiguration and a fallback SSLSocketFactory.
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockedParamsConfig, null);

        // Inject the mocked SSLContext via reflection (the field is private).
        Field sslContextField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockedSslContext);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The socket returned by the factory must be the mocked socket.
        assertSame("Factory should return the socket produced by the underlying SSLSocketFactory",
                mockedSocket, result);

        // Verify that the underlying SSLSocketFactory was invoked exactly once with the same arguments.
        Mockito.verify(mockedSslSocketFactory, Mockito.times(1)).createSocket(host, port);
    }
}
