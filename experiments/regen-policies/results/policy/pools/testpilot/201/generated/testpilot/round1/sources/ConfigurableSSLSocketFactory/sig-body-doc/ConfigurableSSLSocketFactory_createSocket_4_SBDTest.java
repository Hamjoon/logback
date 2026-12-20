package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.UnknownHostException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_4_SBDTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException, IllegalAccessException {
        // Arrange
        final String host = "example.com";
        final int port = 443;

        // Mock the delegate SSLSocketFactory and the socket it creates
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        SSLSocket mockSocket = mock(SSLSocket.class);
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the SSL parameters object that should be configured on the socket
        SSLParameters mockParameters = mock(SSLParameters.class);

        // Create the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // The fields are package‑private in Logback, but we guard against any visibility
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockParameters);

        // Act
        java.net.Socket result = factory.createSocket(host, port);

        // Assert that the returned socket is exactly the mock we supplied
        assertSame("Factory should return the socket produced by the delegate", mockSocket, result);

        // Verify that the delegate was called with the correct arguments
        verify(mockDelegate, times(1)).createSocket(host, port);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", captured);

        // The SSLConfigurableSocket should wrap the same SSLSocket we mocked
        // (SSLConfigurableSocket exposes the underlying socket via getSocket())
        assertSame("SSLConfigurableSocket should wrap the socket returned by the delegate",
                mockSocket, captured.getSocket());
    }
}
