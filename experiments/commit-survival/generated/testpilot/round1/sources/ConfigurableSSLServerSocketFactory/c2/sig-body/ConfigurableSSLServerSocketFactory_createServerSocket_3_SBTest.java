package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange
        int port = 12345;

        // Mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = Mockito.mock(ServerSocketFactory.class);
        // Mock the SSLParameters (the type used by ConfigurableSSLServerSocketFactory)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);
        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Configure the delegate to return the mocked SSLServerSocket
        Mockito.when(delegate.createServerSocket(port)).thenReturn(mockSslSocket);

        // Create the factory under test
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // Act
        ServerSocket result = factory.createServerSocket(port);

        // Assert that the returned socket is exactly the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate", mockSslSocket, result);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<ConfigurableSSLServerSocketFactory.SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(ConfigurableSSLServerSocketFactory.SSLConfigurableServerSocket.class);
        Mockito.verify(parameters).configure(captor.capture());

        // Verify that the configure method received a wrapper that holds the same underlying socket
        ConfigurableSSLServerSocketFactory.SSLConfigurableServerSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure must not be null", wrapper);
        // The wrapper should expose the underlying socket via its getSocket() method (if present)
        // Since the wrapper class is package‑private, we use reflection to inspect the field.
        try {
            java.lang.reflect.Field socketField = wrapper.getClass().getDeclaredField("socket");
            socketField.setAccessible(true);
            Object innerSocket = socketField.get(wrapper);
            assertSame("Wrapper must contain the original SSLServerSocket", mockSslSocket, innerSocket);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the implementation changes, fail the test with a clear message.
            fail("Unable to verify the internal socket of SSLConfigurableServerSocket: " + e);
        }

        // Verify that the delegate's createServerSocket was called exactly once with the correct port
        Mockito.verify(delegate, Mockito.times(1)).createServerSocket(port);
    }
}
