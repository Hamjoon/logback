package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParameters;
import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // Mock the delegate ServerSocketFactory
        ServerSocketFactory mockDelegate = mock(ServerSocketFactory.class);
        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockSslSocket = mock(SSLServerSocket.class);
        when(mockDelegate.createServerSocket(port, backlog, address)).thenReturn(mockSslSocket);

        // Mock the SSLParameters (the object that performs configuration)
        SSLParameters mockParameters = mock(SSLParameters.class);

        // Create the factory under test and inject the mocks via reflection
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        Field delegateField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        Field parametersField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockParameters);

        // Act
        ServerSocket result = factory.createServerSocket(port, backlog, address);

        // Assert that the returned socket is the one produced by the delegate
        assertSame("Factory should return the delegate's SSLServerSocket", mockSslSocket, result);

        // Verify that the delegate was called with the correct arguments
        verify(mockDelegate, times(1)).createServerSocket(port, backlog, address);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());

        SSLConfigurableServerSocket configuredWrapper = captor.getValue();
        // The wrapper should hold the same underlying SSLServerSocket
        assertNotNull("Configured wrapper must not be null", configuredWrapper);
        // Use reflection to obtain the wrapped socket (field name is 'socket' in SSLConfigurableServerSocket)
        Field socketField = SSLConfigurableServerSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object wrapped = socketField.get(configuredWrapper);
        assertSame("Wrapper must contain the original SSLServerSocket", mockSslSocket, wrapped);
    }
}
