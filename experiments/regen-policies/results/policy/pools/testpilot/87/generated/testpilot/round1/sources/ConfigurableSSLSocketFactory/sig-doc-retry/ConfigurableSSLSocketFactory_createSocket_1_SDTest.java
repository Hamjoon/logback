package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 * <p>
 * The test verifies that the factory correctly delegates the socket creation to the
 * {@link SSLSocketFactory} obtained from the configured {@link SSLContext}.
 * </p>
 */
public class ConfigurableSSLSocketFactory_createSocket_1_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // --- Arrange ---------------------------------------------------------

        // Mock objects
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory fallbackFactory = Mockito.mock(SSLSocketFactory.class);

        // Define the behaviour of the mocked factory
        InetAddress remoteAddr = InetAddress.getByName("127.0.0.1");
        int remotePort = 8443;
        InetAddress localAddr = InetAddress.getByName("127.0.0.1");
        int localPort = 0; // let the OS pick a free port

        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(mockSocket);

        // Instance under test – use the constructor that the class actually provides
        ConfigurableSSLSocketFactory factoryUnderTest =
                new ConfigurableSSLSocketFactory(mockParamsConfig, fallbackFactory);

        // Inject the mocked SSLContext via reflection (the field is private)
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factoryUnderTest, mockContext);

        // --- Act -------------------------------------------------------------

        Socket result = factoryUnderTest.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // --- Assert ----------------------------------------------------------

        // The returned socket must be the one produced by the mocked SSLSocketFactory
        assertSame("Factory should return the socket created by the underlying SSLSocketFactory",
                mockSocket, result);

        // Verify that delegation really happened
        Mockito.verify(mockFactory, Mockito.times(1))
               .createSocket(remoteAddr, remotePort, localAddr, localPort);
    }
}
