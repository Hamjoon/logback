package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_3_SBTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException {
        // Arrange
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        // Mock the socket that the delegate will return
        SSLSocket mockSocket = mock(SSLSocket.class);
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);

        // Mock the SSLParametersConfiguration that performs configuration
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);

        // Create the factory instance with the mocked collaborators
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);

        // Act
        java.net.Socket result = factory.createSocket(host, port, localHost, localPort);

        // Assert that the delegate was called with the correct arguments
        verify(delegate, times(1)).createSocket(host, port, localHost, localPort);

        // Verify that the parameters configuration was applied to the socket returned by the delegate
        ArgumentCaptor<SSLSocket> socketCaptor = ArgumentCaptor.forClass(SSLSocket.class);
        verify(parameters, times(1)).configure(socketCaptor.capture());
        SSLSocket configuredSocket = socketCaptor.getValue();
        assertSame("The socket passed to configure must be the one returned by the delegate",
                mockSocket, configuredSocket);

        // Finally, the factory should return the same socket instance it received from the delegate
        assertSame("Factory should return the delegate's socket", mockSocket, result);
    }
}
