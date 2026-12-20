package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(java.net.InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ------------------------------------------------------------ Arrange
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        // Mock the low‑level socket that the underlying SSLSocketFactory will return.
        Socket expectedSocket = Mockito.mock(Socket.class);

        // Mock the SSLSocketFactory that the ConfigurableSSLSocketFactory delegates to.
        SSLSocketFactory mockDelegateFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockDelegateFactory.createSocket(host, port)).thenReturn(expectedSocket);

        // Mock an SSLContext that supplies the mocked SSLSocketFactory.
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);

        // Mock the SSLParametersConfiguration required by the constructor.
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the factory under test using the constructor that accepts the required arguments.
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockParamsConfig, mockDelegateFactory);

        // -----------------------------------------------------------------
        // Inject the mocked SSLContext via reflection (the field is private).
        java.lang.reflect.Field ctxField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockSslContext);

        // Force the factory to (re)configure its internal delegate.
        java.lang.reflect.Method configureMethod = ConfigurableSSLSocketFactory.class
                .getDeclaredMethod("configure");
        configureMethod.setAccessible(true);
        configureMethod.invoke(factory);

        // --------------------------------------------------------------- Act
        Socket actualSocket = factory.createSocket(host, port);

        // ------------------------------------------------------------ Assert
        assertSame(
                "The socket returned by the factory should be the one supplied by the delegate",
                expectedSocket,
                actualSocket);
        Mockito.verify(mockDelegateFactory).createSocket(host, port);
    }
}
