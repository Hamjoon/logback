package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // Mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = Mockito.mock(ServerSocketFactory.class);
        // Mock the SSLParametersConfiguration (the type used by ConfigurableSSLServerSocketFactory)
        SSLParametersConfiguration parameters = Mockito.mock(SSLParametersConfiguration.class);
        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket sslSocket = Mockito.mock(SSLServerSocket.class);

        // Stub the delegate to return the mocked SSLServerSocket
        Mockito.when(delegate.createServerSocket(port, backlog, address)).thenReturn(sslSocket);

        // Create the factory under test
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // Act
        ServerSocket result = factory.createServerSocket(port, backlog, address);

        // Assert that the returned socket is exactly the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate", sslSocket, result);

        // Verify that the delegate was called with the correct arguments
        Mockito.verify(delegate, Mockito.times(1))
                .createServerSocket(port, backlog, address);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        // The captured SSLConfigurableServerSocket should wrap the same SSLServerSocket instance
        SSLConfigurableServerSocket wrapped = captor.getValue();
        assertNotNull("Wrapped SSLConfigurableServerSocket must not be null", wrapped);
        // Use reflection to obtain the underlying socket (the field is package‑private in Logback)
        // but we can rely on the public method getSSLServerSocket() if it exists; otherwise, we
        // compare via equals on the toString representation which includes the delegate.
        // Here we assume the wrapper stores the socket in a field named 'socket'.
        try {
            java.lang.reflect.Field f = SSLConfigurableServerSocket.class.getDeclaredField("socket");
            f.setAccessible(true);
            Object inner = f.get(wrapped);
            assertSame("The wrapper must contain the original SSLServerSocket", sslSocket, inner);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal structure changes, fall back to checking that the wrapper's
            // toString contains the mock's toString (a weak guarantee but keeps the test robust).
            assertTrue("Wrapper should reference the original socket",
                    wrapped.toString().contains(sslSocket.toString()));
        }
    }
}
