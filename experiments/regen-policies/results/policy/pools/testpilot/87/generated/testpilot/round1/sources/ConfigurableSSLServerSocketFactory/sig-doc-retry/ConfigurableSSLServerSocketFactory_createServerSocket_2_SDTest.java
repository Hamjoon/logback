package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.net.ServerSocket;
import java.lang.reflect.Field;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange – prepare the mocks that will be used by the factory
        int port = 0;          // let the OS pick a free port (the value is irrelevant for the mock)
        int backlog = 50;

        // Mock the SSLContext hierarchy
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLServerSocketFactory mockFactoryFromContext = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // The SSLContext must return our mocked factory
        Mockito.when(mockContext.getServerSocketFactory()).thenReturn(mockFactoryFromContext);
        // The factory must return the mocked socket when asked to create one
        Mockito.when(mockFactoryFromContext.createServerSocket(port, backlog)).thenReturn(mockSocket);

        // Mock the configuration object required by the constructor
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);
        // Mock the fallback factory that the constructor also expects (it will not be used because we inject the SSLContext)
        SSLServerSocketFactory dummyFallbackFactory = Mockito.mock(SSLServerSocketFactory.class);

        // Create the factory under test using the required constructor
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(mockConfig, dummyFallbackFactory);

        // Inject the mocked SSLContext via reflection (the field is private)
        Field ctxField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // Act – invoke the method under test
        ServerSocket result = factory.createServerSocket(port, backlog);

        // Assert – the returned socket should be exactly the mock we prepared
        assertSame("The socket returned by createServerSocket should be the mock socket",
                mockSocket, result);

        // Verify that the underlying factory was called with the correct arguments
        Mockito.verify(mockFactoryFromContext).createServerSocket(port, backlog);
    }
}
