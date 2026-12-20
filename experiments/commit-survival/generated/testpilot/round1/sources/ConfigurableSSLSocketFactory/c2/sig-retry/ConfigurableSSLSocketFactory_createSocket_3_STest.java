package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests the {@code createSocket(String, int, InetAddress, int)} method of
 * {@link ConfigurableSSLSocketFactory}. The test replaces the internal {@code SSLContext}
 * with a mock that returns a mock {@code SSLSocketFactory}. The mock socket factory is
 * configured to return a mock {@code SSLSocket} when the target method is invoked.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned socket is exactly the mock socket supplied by the delegate.</li>
 *   <li>The delegate's {@code createSocket} method is called with the same arguments
 *       that were passed to {@code ConfigurableSSLSocketFactory#createSocket}.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_3_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Test data
        final String host = "example.com";
        final int port = 443;
        final InetAddress localHost = InetAddress.getByName("127.0.0.1");
        final int localPort = 0; // let the system pick a free port

        // Mock the SSLSocket that will be returned
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);

        // Mock the SSLSocketFactory that will be returned by the SSLContext
        SSLSocketFactory mockDelegateFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockDelegateFactory.createSocket(host, port, localHost, localPort))
               .thenReturn(mockSslSocket);

        // Mock the SSLContext to return the mocked delegate factory
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);

        // Mock SSLParametersConfiguration (required by the constructor)
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the ConfigurableSSLSocketFactory under test.
        // The second constructor argument (delegate) can be null because we inject the
        // mocked SSLContext directly.
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockParamsConfig, null);

        // Inject the mocked SSLContext into the private field "sslContext"
        Field sslContextField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockSslContext);

        // Act ----------------------------------------------------------------
        Socket resultSocket = factory.createSocket(host, port, localHost, localPort);

        // Assert -------------------------------------------------------------
        // The socket returned must be the mock we prepared
        assertSame("The socket returned by createSocket should be the mock socket",
                mockSslSocket, resultSocket);

        // Verify that the delegate factory was called exactly once with the same arguments
        Mockito.verify(mockDelegateFactory, Mockito.times(1))
               .createSocket(host, port, localHost, localPort);
    }
}
