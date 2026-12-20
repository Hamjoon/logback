package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.UnknownHostException;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SBDTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException {
        // ------------------------------------------------------------
        // Arrange – create the mocks required for the test
        // ------------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(mockDelegate.createSocket("example.com", 8443)).thenReturn(mockSocket);

        // Mock the SSLParametersConfiguration used by ConfigurableSSLSocketFactory
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);

        // Create the factory instance using the constructor that accepts the
        // configuration and the delegate. No reflection is needed.
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        java.net.Socket result = factory.createSocket("example.com", 8443);

        // ------------------------------------------------------------
        // Assert – verify the behaviour
        // ------------------------------------------------------------
        // The socket returned by the factory must be the one produced by the delegate
        assertSame("Factory should return the socket produced by the delegate",
                mockSocket, result);

        // Verify that the configuration's configure method was called exactly once
        // with the socket returned by the delegate.
        ArgumentCaptor<SSLSocket> socketCaptor = ArgumentCaptor.forClass(SSLSocket.class);
        Mockito.verify(mockParameters, Mockito.times(1)).configure(socketCaptor.capture());
        assertSame("configure should be called with the delegate socket",
                mockSocket, socketCaptor.getValue());
    }
}
