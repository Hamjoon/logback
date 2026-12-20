package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_3_SBTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException, IllegalAccessException {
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

        // Mock the SSLParameters (logback's class) that performs configuration
        SSLParameters parameters = mock(SSLParameters.class);

        // Create the factory instance and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // Act
        java.net.Socket result = factory.createSocket(host, port, localHost, localPort);

        // Assert that the delegate was called with the correct arguments
        verify(delegate, times(1)).createSocket(host, port, localHost, localPort);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        SSLConfigurableSocket configuredSocket = captor.getValue();
        // The SSLConfigurableSocket should wrap the socket returned by the delegate
        assertNotNull("Configured socket wrapper must not be null", configuredSocket);
        // SSLConfigurableSocket exposes the underlying socket via getSocket()
        // (this is the API used by Logback; if the method name changes, adjust accordingly)
        assertSame("The underlying socket must be the one returned by the delegate",
                mockSocket, configuredSocket.getSocket());

        // Finally, the factory should return the same socket instance it received from the delegate
        assertSame("Factory should return the delegate's socket", mockSocket, result);
    }
}
