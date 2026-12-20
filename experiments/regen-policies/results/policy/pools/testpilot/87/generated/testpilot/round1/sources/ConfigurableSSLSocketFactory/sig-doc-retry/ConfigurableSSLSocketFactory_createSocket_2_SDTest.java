package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(java.net.InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – prepare a mock SSLSocketFactory that returns a mock SSLSocket
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        SSLSocketFactory mockDelegateFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockDelegateFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the SSLParametersConfiguration – it is not used directly in this test,
        // but the constructor of ConfigurableSSLSocketFactory requires it.
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the factory under test using the constructor that accepts the configuration
        // and the delegate SSLSocketFactory.
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, mockDelegateFactory);

        // Act – invoke the method under test
        Socket result = factory.createSocket(host, port);

        // Assert – the returned socket should be the mock we prepared
        assertSame(
                "The socket returned by createSocket should be the one supplied by the mock SSLSocketFactory",
                mockSocket,
                result
        );

        // Verify that the underlying SSLSocketFactory was called exactly once with the expected arguments
        Mockito.verify(mockDelegateFactory, Mockito.times(1)).createSocket(host, port);
    }
}
