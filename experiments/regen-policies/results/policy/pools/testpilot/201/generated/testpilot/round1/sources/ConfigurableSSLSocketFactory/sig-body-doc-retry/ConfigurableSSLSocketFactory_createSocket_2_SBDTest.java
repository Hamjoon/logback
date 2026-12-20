package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_2_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);

        // Mock the SSL parameters holder used by ConfigurableSSLSocketFactory
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);

        // Mock the socket that the delegate will return
        SSLSocket mockedSocket = mock(SSLSocket.class);

        // Deterministic host/port
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;

        // Stub the delegate to return the mocked socket
        when(delegate.createSocket(host, port)).thenReturn(mockedSocket);

        // Create the factory instance using the constructor that accepts the
        // parameters holder and the delegate factory
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(parameters, delegate);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        java.net.Socket result = factory.createSocket(host, port);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The returned socket must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate",
                mockedSocket, result);

        // Verify that the delegate's createSocket was invoked exactly once
        verify(delegate, times(1)).createSocket(host, port);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // The captured SSLConfigurableSocket must wrap the same underlying SSLSocket
        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", captured);

        // Use reflection to obtain the wrapped socket (the inner class does not expose a public getter in all versions)
        java.lang.reflect.Field socketField =
                SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object wrapped = socketField.get(captured);
        assertSame("SSLConfigurableSocket should wrap the socket returned by the delegate",
                mockedSocket, wrapped);
    }
}
