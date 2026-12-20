package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests the {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)} method.
 *
 * The test replaces the internal {@link SSLContext} with a mock that returns a mock
 * {@link SSLSocketFactory}. The mock socket factory is programmed to return a mock
 * {@link SSLSocket} when its {@code createSocket} method is invoked. The test then
 * verifies that the socket returned by {@code ConfigurableSSLSocketFactory#createSocket}
 * is exactly the mock socket and that the underlying factory received the expected
 * arguments.
 */
public class ConfigurableSSLSocketFactory_createSocket_1_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // --- Arrange ---------------------------------------------------------

        // Mock objects
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory delegateFactory = Mockito.mock(SSLSocketFactory.class); // not used, just to satisfy ctor

        // Define behaviour of the mock factory
        InetAddress remoteAddr = InetAddress.getByName("192.0.2.1"); // TEST-NET-1 address
        int remotePort = 443;
        InetAddress localAddr = InetAddress.getByName("127.0.0.1");
        int localPort = 0; // let the system pick a local port

        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(mockSocket);

        // Instance under test – use the constructor that requires SSLParametersConfiguration
        // and a delegate SSLSocketFactory (the delegate is not used because we inject a mock SSLContext).
        ConfigurableSSLSocketFactory factoryUnderTest =
                new ConfigurableSSLSocketFactory(mockConfig, delegateFactory);

        // Inject the mock SSLContext into the private field "sslContext"
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factoryUnderTest, mockContext);

        // --- Act -------------------------------------------------------------

        Socket result = factoryUnderTest.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // --- Assert ----------------------------------------------------------

        // The socket returned must be the mock socket we programmed.
        assertSame("The socket returned by createSocket should be the mock socket",
                mockSocket, result);

        // Verify that the underlying SSLSocketFactory was called with the exact arguments.
        Mockito.verify(mockFactory, Mockito.times(1))
               .createSocket(remoteAddr, remotePort, localAddr, localPort);
    }
}
