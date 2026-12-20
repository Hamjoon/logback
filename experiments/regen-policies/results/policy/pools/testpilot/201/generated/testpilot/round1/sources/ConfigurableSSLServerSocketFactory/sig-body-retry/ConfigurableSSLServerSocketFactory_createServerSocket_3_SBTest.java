package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange
        int port = 12345;

        // Mock the delegate SSLServerSocketFactory
        SSLServerSocketFactory delegate = mock(SSLServerSocketFactory.class);
        // Mock the SSLParametersConfiguration used by ConfigurableSSLServerSocketFactory
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);
        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket sslSocket = mock(SSLServerSocket.class);

        // When the delegate is asked to create a socket, return the mocked SSLServerSocket
        when(delegate.createServerSocket(port)).thenReturn(sslSocket);

        // Create an instance of the class under test using the proper constructor
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);

        // Act
        ServerSocket result = factory.createServerSocket(port);

        // Assert that the returned socket is exactly the one produced by the delegate
        assertSame("Factory should return the delegate's SSLServerSocket", sslSocket, result);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        SSLConfigurableServerSocket capturedWrapper = captor.getValue();
        assertNotNull("configure should be called with a non‑null wrapper", capturedWrapper);

        // Verify that the wrapper really wraps the SSLServerSocket we mocked
        // (SSLConfigurableServerSocket does not expose the wrapped socket publicly,
        // so we reach in via reflection)
        Field socketField = capturedWrapper.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(capturedWrapper);
        assertSame("The wrapper must contain the original SSLServerSocket", sslSocket, innerSocket);
    }
}
