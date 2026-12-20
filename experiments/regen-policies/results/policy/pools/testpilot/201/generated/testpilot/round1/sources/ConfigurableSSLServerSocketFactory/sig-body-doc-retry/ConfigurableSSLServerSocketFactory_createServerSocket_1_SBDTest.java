package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import ch.qos.logback.core.net.ssl.SSLParameters;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // Mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = mock(ServerSocketFactory.class);
        // Mock the SSLParameters (the class that performs the configuration)
        SSLParameters parameters = mock(SSLParameters.class);
        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockedSocket = mock(SSLServerSocket.class);

        // Stub the delegate to return the mocked SSLServerSocket
        when(delegate.createServerSocket(port, backlog, address)).thenReturn(mockedSocket);

        // Create the factory under test, injecting the mocks
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // Act
        SSLServerSocket result = (SSLServerSocket) factory.createServerSocket(port, backlog, address);

        // Assert that the returned socket is exactly the one supplied by the delegate
        assertSame("Factory should return the socket produced by the delegate", mockedSocket, result);

        // Verify that the delegate was called with the correct arguments
        verify(delegate, times(1)).createServerSocket(port, backlog, address);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // The captured object must be an SSLConfigurableServerSocket wrapping the same socket
        SSLConfigurableServerSocket configWrapper = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableServerSocket", configWrapper);
        // Use reflection to obtain the underlying socket (the field is private in the real class)
        // The real SSLConfigurableServerSocket stores the socket in a field named 'socket'.
        // Access it reflectively to confirm it is the mocked socket.
        try {
            java.lang.reflect.Field f = SSLConfigurableServerSocket.class.getDeclaredField("socket");
            f.setAccessible(true);
            Object innerSocket = f.get(configWrapper);
            assertSame("The SSLConfigurableServerSocket must wrap the socket returned by the delegate",
                    mockedSocket, innerSocket);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect SSLConfigurableServerSocket internals: " + e);
        }
    }
}
