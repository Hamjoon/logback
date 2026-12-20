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

        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // The SSLContext must return our mocked factory
        Mockito.when(mockContext.getServerSocketFactory()).thenReturn(mockFactory);
        // The factory must return the mocked socket when asked to create one
        Mockito.when(mockFactory.createServerSocket(port, backlog)).thenReturn(mockSocket);

        // Create the factory under test and inject the mocked SSLContext via reflection
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();
        Field ctxField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // Act – invoke the method under test
        ServerSocket result = factory.createServerSocket(port, backlog);

        // Assert – the returned socket should be exactly the mock we prepared
        assertSame("The socket returned by createServerSocket should be the mock socket",
                mockSocket, result);

        // Verify that the underlying factory was called with the correct arguments
        Mockito.verify(mockFactory).createServerSocket(port, backlog);
    }
}
