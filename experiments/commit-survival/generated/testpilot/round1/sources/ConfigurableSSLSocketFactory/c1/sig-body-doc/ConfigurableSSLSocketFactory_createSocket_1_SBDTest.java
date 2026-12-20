package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_1_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mocks for the delegate factory and the parameters configuration
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);
        SSLSocket mockedSocket = mock(SSLSocket.class);

        // Sample addresses and ports
        InetAddress remoteAddr = InetAddress.getByName("1.2.3.4");
        int remotePort = 1234;
        InetAddress localAddr = InetAddress.getByName("5.6.7.8");
        int localPort = 5678;

        // The delegate should return the mocked SSLSocket
        when(delegate.createSocket(remoteAddr, remotePort, localAddr, localPort))
                .thenReturn(mockedSocket);

        // Create the factory instance and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // ----- act -----------------------------------------------------------
        // Call the method under test
        java.net.Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // ----- assert --------------------------------------------------------
        // The returned socket must be the one supplied by the delegate
        assertSame("Factory should return the socket created by the delegate",
                mockedSocket, result);

        // Verify that the delegate was called exactly once with the supplied arguments
        verify(delegate, times(1))
                .createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", captured);

        // Using reflection to inspect the wrapped socket (avoids depending on a public getter)
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(captured);
        assertSame("The SSLConfigurableSocket must wrap the socket returned by the delegate",
                mockedSocket, innerSocket);
    }
}
