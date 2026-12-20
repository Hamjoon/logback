package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_1_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – mock collaborators
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);
        SSLSocket mockedSocket = mock(SSLSocket.class);

        InetAddress remoteAddr = InetAddress.getByName("1.2.3.4");
        InetAddress localAddr = InetAddress.getByName("5.6.7.8");
        int remotePort = 1234;
        int localPort = 5678;

        // delegate should return the mocked SSLSocket
        when(delegate.createSocket(remoteAddr, remotePort, localAddr, localPort))
                .thenReturn(mockedSocket);

        // Build the factory with the mocked collaborators
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);

        // Act – invoke the method under test
        java.net.Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Assert – the socket returned is the wrapper created by the factory
        assertNotNull("Factory should not return null", result);
        assertTrue("Factory should return an SSLConfigurableSocket",
                result instanceof SSLConfigurableSocket);

        SSLConfigurableSocket wrapper = (SSLConfigurableSocket) result;

        // Verify that the delegate was called with the exact arguments
        verify(delegate, times(1)).createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // The captured wrapper must be the same instance that the factory returned
        SSLConfigurableSocket capturedWrapper = captor.getValue();
        assertSame("The wrapper passed to configure must be the same instance returned by the factory",
                wrapper, capturedWrapper);

        // Verify that the wrapper really encapsulates the socket returned by the delegate.
        // SSLConfigurableSocket does not expose the underlying socket via a public API,
        // so we use reflection to inspect the private field that holds it.
        Field socketField = wrapper.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object underlying = socketField.get(wrapper);
        assertSame("Wrapper must encapsulate the socket returned by the delegate",
                mockedSocket, underlying);
    }
}
