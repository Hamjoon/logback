package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 * The test replaces the internal {@link SSLContext} with a mock that returns a
 * mocked {@link SSLSocketFactory}. This allows us to verify that the
 * {@code createSocket} call is delegated correctly and that the socket returned
 * by the factory is the one produced by the underlying {@code SSLSocketFactory}.
 */
public class ConfigurableSSLSocketFactory_createSocket_1_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mocks for the low‑level SSLSocketFactory and the socket it creates
        // -----------------------------------------------------------------
        SSLSocketFactory mockSslSocketFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        InetAddress remoteAddr = InetAddress.getByName("127.0.0.1");
        InetAddress localAddr  = InetAddress.getByName("127.0.0.2");
        int remotePort = 8443;
        int localPort  = 0; // let the OS pick a local port

        // When the mock factory receives the exact parameters, return the mock socket
        Mockito.when(mockSslSocketFactory.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(mockSocket);

        // -----------------------------------------------------------------
        // Mock an SSLContext that hands out the mocked SSLSocketFactory
        // -----------------------------------------------------------------
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockSslSocketFactory);

        // -----------------------------------------------------------------
        // Mock the constructor arguments required by ConfigurableSSLSocketFactory
        // -----------------------------------------------------------------
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);
        // The second constructor argument is a fallback SSLSocketFactory; we can give a dummy mock.
        SSLSocketFactory dummyFallbackFactory = Mockito.mock(SSLSocketFactory.class);

        // -----------------------------------------------------------------
        // Create the ConfigurableSSLSocketFactory under test
        // -----------------------------------------------------------------
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockParamsConfig, dummyFallbackFactory);

        // -----------------------------------------------------------------
        // Inject the mocked SSLContext via reflection (the field is private)
        // -----------------------------------------------------------------
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockSslContext);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // -----------------------------------------------------------------
        // Assert – the socket returned is the mock we prepared
        // -----------------------------------------------------------------
        assertThat(result, is(sameInstance(mockSocket)));

        // Verify that delegation happened exactly once with the expected arguments
        Mockito.verify(mockSslSocketFactory, Mockito.times(1))
               .createSocket(remoteAddr, remotePort, localAddr, localPort);
    }
}
