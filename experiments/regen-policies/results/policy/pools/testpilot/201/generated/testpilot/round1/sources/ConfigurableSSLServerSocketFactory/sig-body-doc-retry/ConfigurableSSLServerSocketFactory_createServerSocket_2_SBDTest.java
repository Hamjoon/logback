package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange
        int port = 12345;
        int backlog = 50;

        // Mock the delegate ServerSocketFactory
        ServerSocketFactory delegate = mock(ServerSocketFactory.class);
        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockSocket = mock(SSLServerSocket.class);
        when(delegate.createServerSocket(port, backlog)).thenReturn(mockSocket);

        // Mock the SSLParameters (the configurator)
        SSLParameters parameters = mock(SSLParameters.class);

        // Create the factory under test
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        // Act
        SSLServerSocket returnedSocket = (SSLServerSocket) factory.createServerSocket(port, backlog);

        // Assert that the socket returned by the factory is the one supplied by the delegate
        assertSame("Factory should return the socket produced by the delegate", mockSocket, returnedSocket);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // Verify that the captured SSLConfigurableServerSocket wraps the mock socket
        SSLConfigurableServerSocket wrapped = captor.getValue();
        assertNotNull("Configured SSLConfigurableServerSocket must not be null", wrapped);
        // The wrapper should expose the underlying socket via getServerSocket()
        assertSame("Configured wrapper must contain the original socket", mockSocket, wrapped.getServerSocket());
    }
}
