package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_1_SBDTest {

    @Test
    public void testCreateSocket() throws IOException {
        // Arrange – mock collaborators
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        SSLParameters parameters = mock(SSLParameters.class);
        SSLSocket mockedSocket = mock(SSLSocket.class);

        InetAddress remoteAddr = InetAddress.getByName("1.2.3.4");
        InetAddress localAddr = InetAddress.getByName("5.6.7.8");
        int remotePort = 1234;
        int localPort = 5678;

        // delegate should return the mocked SSLSocket
        when(delegate.createSocket(remoteAddr, remotePort, localAddr, localPort)).thenReturn(mockedSocket);

        // Build the factory and inject the mocks
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();
        factory.setDelegate(delegate);
        factory.setParameters(parameters);

        // Act – invoke the method under test
        java.net.Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Assert – the socket returned is the one from the delegate
        assertSame("Factory should return the socket produced by the delegate", mockedSocket, result);

        // Verify that the delegate was called with the exact arguments
        verify(delegate, times(1)).createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // The configured wrapper must contain the same underlying socket
        SSLConfigurableSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure must not be null", wrapper);
        // SSLConfigurableSocket exposes the underlying socket via getSocket()
        // (if such a method does not exist, reflection could be used, but the public API provides it)
        assertSame("Wrapper must encapsulate the socket returned by the delegate",
                mockedSocket, wrapper.getSocket());
    }
}
