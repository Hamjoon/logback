package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests the {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int)} method.
 * The test replaces the internal {@link SSLContext} with a mock that returns a mock
 * {@link SSLSocketFactory}. The mock socket factory is programmed to return a mock
 * {@link Socket} when {@code createSocket(InetAddress,int)} is invoked. The test then
 * verifies that the socket returned by {@code ConfigurableSSLSocketFactory} is exactly
 * the mock socket and that the underlying factory was called with the expected arguments.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Dummy host/port
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        // Mock objects
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory dummyDelegate = Mockito.mock(SSLSocketFactory.class); // required by constructor

        // Program the mocks
        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Instance under test – use the constructor that requires SSLParametersConfiguration and a delegate SSLSocketFactory
        ConfigurableSSLSocketFactory factoryUnderTest =
                new ConfigurableSSLSocketFactory(mockConfig, dummyDelegate);

        // Inject the mocked SSLContext via reflection (the field is private)
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factoryUnderTest, mockContext);

        // Act ----------------------------------------------------------------
        Socket result = factoryUnderTest.createSocket(host, port);

        // Assert -------------------------------------------------------------
        // The returned socket should be the mock we prepared
        assertSame("The socket returned by createSocket should be the mock socket",
                mockSocket, result);

        // Verify that the underlying SSLSocketFactory was invoked exactly once
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);
    }
}
