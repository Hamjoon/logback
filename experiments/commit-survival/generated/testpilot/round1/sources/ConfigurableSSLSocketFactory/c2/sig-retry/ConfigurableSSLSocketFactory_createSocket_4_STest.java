package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocketFactory;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 * The test supplies a mock {@link SSLSocketFactory} via the constructor
 * (the required {@link SSLParametersConfiguration} is also mocked) and
 * verifies that the call is correctly delegated and the returned socket
 * is the mock.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange: create the mocks required by the constructor
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        String host = "example.com";
        int port = 1234;

        // Stub the delegate to return the mock socket for the given host/port
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // Create the factory under test, injecting the mocked configuration and delegate
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        // Act: invoke the method under test
        Socket result = factory.createSocket(host, port);

        // Assert: the returned socket is the mock and the delegate was called exactly once
        assertSame("The socket returned by createSocket should be the mock socket supplied by the delegate",
                mockSocket, result);
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(host, port);
    }
}
