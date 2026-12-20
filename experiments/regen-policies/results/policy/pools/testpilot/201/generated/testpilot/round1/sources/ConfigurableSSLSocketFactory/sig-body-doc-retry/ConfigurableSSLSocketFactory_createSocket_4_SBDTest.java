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

        // Mock the SSL parameters configuration object that should be configured on the socket
        SSLParametersConfiguration mockParameters = mock(SSLParametersConfiguration.class);

        // Create the factory under test and inject the mocks via the public constructor
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);

        // Act
        java.net.Socket result = factory.createSocket(host, port);

        // Assert that the returned socket is exactly the mock we supplied (wrapped in SSLConfigurableSocket)
        assertTrue("Factory should return an SSLConfigurableSocket", result instanceof SSLConfigurableSocket);
        SSLConfigurableSocket configurableResult = (SSLConfigurableSocket) result;
        assertSame("The underlying socket of the returned SSLConfigurableSocket must be the mock socket",
                mockSocket, configurableResult.getSocket());

        // Verify that the delegate was called with the correct arguments
        verify(mockDelegate, times(1)).createSocket(host, port);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", captured);
        assertSame("SSLConfigurableSocket passed to configure should wrap the socket returned by the delegate",
                mockSocket, captured.getSocket());
    }
}
