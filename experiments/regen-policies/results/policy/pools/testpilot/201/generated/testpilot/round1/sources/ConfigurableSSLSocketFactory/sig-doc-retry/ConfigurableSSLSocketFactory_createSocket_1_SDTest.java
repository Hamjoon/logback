package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 * The test verifies that the factory delegates the call to the underlying {@link SSLSocketFactory}
 * obtained from the {@link SSLContext} and returns the socket produced by that delegate.
 */
public class ConfigurableSSLSocketFactory_createSocket_1_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // --- arrange ---------------------------------------------------------
        // Mock the dependencies required by the constructor
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory placeholderFactory = Mockito.mock(SSLSocketFactory.class); // not used directly

        // Create the factory under test using the constructor that matches the class definition
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, placeholderFactory);

        // Mock the SSLContext and the SSLSocketFactory it should return
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockSslFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);

        // Program the mocks
        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockSslFactory);
        Mockito.when(mockSslFactory.createSocket(
                Mockito.any(InetAddress.class),
                Mockito.anyInt(),
                Mockito.any(InetAddress.class),
                Mockito.anyInt()))
                .thenReturn(mockSocket);

        // Inject the mocked SSLContext into the ConfigurableSSLSocketFactory instance
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // Define test parameters
        InetAddress remoteAddress = InetAddress.getByName("1.2.3.4");
        int remotePort = 1234;
        InetAddress localAddress = InetAddress.getByName("5.6.7.8");
        int localPort = 5678;

        // --- act -------------------------------------------------------------
        Socket result = factory.createSocket(remoteAddress, remotePort, localAddress, localPort);

        // --- assert ----------------------------------------------------------
        // The socket returned by the factory must be the mock we prepared
        assertSame("Factory should return the socket produced by the delegate", mockSocket, result);

        // Verify that the delegate's createSocket method was called with the exact arguments
        Mockito.verify(mockSslFactory, Mockito.times(1)).createSocket(
                remoteAddress, remotePort, localAddress, localPort);
    }
}
