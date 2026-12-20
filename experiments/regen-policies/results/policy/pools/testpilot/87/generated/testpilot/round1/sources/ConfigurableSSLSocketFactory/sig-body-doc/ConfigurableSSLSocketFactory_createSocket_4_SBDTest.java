package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_4_SBDTest {

    /**
     * A thin subclass that allows us to inject mocked collaborators into the
     * package‑private fields of {@link ConfigurableSSLSocketFactory}.
     */
    private static class TestableConfigurableSSLSocketFactory extends ConfigurableSSLSocketFactory {
        TestableConfigurableSSLSocketFactory(SSLSocketFactory delegate,
                                            SSLParameters parameters) {
            this.delegate = delegate;
            this.parameters = parameters;
        }
    }

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException {
        // Arrange
        final String host = "example.com";
        final int port = 443;

        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        SSLParameters mockParameters = mock(SSLParameters.class);
        SSLSocket mockSocket = mock(SSLSocket.class);

        // delegate.createSocket(host, port) should return our mock SSLSocket
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        ConfigurableSSLSocketFactory factory =
                new TestableConfigurableSSLSocketFactory(mockDelegate, mockParameters);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert the returned socket is exactly the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate",
                mockSocket, result);

        // Verify that the delegate was called once with the correct arguments
        verify(mockDelegate, times(1)).createSocket(host, port);

        // Capture the SSLConfigurableSocket passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());

        // The captured SSLConfigurableSocket must wrap the same SSLSocket instance
        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("Captured SSLConfigurableSocket must not be null", captured);
        assertSame("SSLConfigurableSocket should wrap the socket returned by the delegate",
                mockSocket, captured.getSocket());
    }
}
