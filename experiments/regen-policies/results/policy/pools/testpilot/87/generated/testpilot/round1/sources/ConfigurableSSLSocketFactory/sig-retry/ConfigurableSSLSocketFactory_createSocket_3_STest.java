package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests the {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)} method.
 * The test replaces the internal {@code SSLSocketFactory} delegate with a Mockito mock
 * and verifies that the call is correctly delegated and that the returned {@link Socket}
 * is the one produced by the mock.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_STest {

    @Test
    public void testCreateSocket() throws IOException {
        // Arrange – test data
        final String host = "example.com";
        final int port = 443;
        final InetAddress localHost = InetAddress.getByName("127.0.0.1");
        final int localPort = 0; // let the OS pick a free port

        // Mock the underlying SSLSocketFactory and the Socket it should return
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockDelegate.createSocket(host, port, localHost, localPort))
               .thenReturn(mockSocket);

        // Mock a (dummy) SSLParametersConfiguration – its behaviour is irrelevant for this test
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create a ConfigurableSSLSocketFactory that uses our mock delegate
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        // Act – invoke the method under test
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // Assert – the socket returned is the mock and the delegate was called correctly
        assertThat("Returned socket should be the mock produced by the delegate",
                result, sameInstance(mockSocket));

        Mockito.verify(mockDelegate, Mockito.times(1))
               .createSocket(host, port, localHost, localPort);
    }
}
