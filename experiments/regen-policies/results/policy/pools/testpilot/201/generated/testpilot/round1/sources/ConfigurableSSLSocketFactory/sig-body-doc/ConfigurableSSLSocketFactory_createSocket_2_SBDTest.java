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

public class ConfigurableSSLSocketFactory_createSocket_2_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        // Mock the SSL parameters holder (the type used by ConfigurableSSLSocketFactory)
        SSLParameters parameters = mock(SSLParameters.class);
        // Mock the socket that the delegate will return
        SSLSocket mockedSocket = mock(SSLSocket.class);
        // Choose a deterministic host/port
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;

        // Stub the delegate to return the mocked socket
        when(delegate.createSocket(host, port)).thenReturn(mockedSocket);

        // Create the factory instance and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // The fields are private; set them reflectively
        java.lang.reflect.Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        java.lang.reflect.Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // Act ----------------------------------------------------------------
        java.net.Socket result = factory.createSocket(host, port);

        // Assert -------------------------------------------------------------
        // The returned socket must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate", mockedSocket, result);

        // Verify that the delegate's createSocket was invoked exactly once with the given arguments
        verify(delegate, times(1)).createSocket(host, port);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // The captured SSLConfigurableSocket must wrap the same underlying SSLSocket
        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", captured);
        // SSLConfigurableSocket provides a getSocket() accessor; verify it points to the mocked socket
        assertSame("SSLConfigurableSocket should wrap the socket returned by the delegate",
                mockedSocket, captured.getSocket());
    }
}
