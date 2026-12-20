package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

import org.mockito.Mockito;

import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(java.net.InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;

        // Mock the low‑level socket that the factory should return.
        Socket mockSocket = Mockito.mock(Socket.class);

        // Mock the SSLSocketFactory that the ConfigurableSSLSocketFactory will delegate to.
        SSLSocketFactory mockSslSocketFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockSslSocketFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the SSLParametersConfiguration – the factory requires it but does not use it in this test.
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the ConfigurableSSLSocketFactory under test, injecting the mocked dependencies.
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockParamsConfig, mockSslSocketFactory);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        assertThat("The socket returned by the factory should be the one supplied by the mocked SSLSocketFactory",
                result, sameInstance(mockSocket));

        // Verify that the underlying SSLSocketFactory was invoked exactly once with the expected arguments.
        Mockito.verify(mockSslSocketFactory, Mockito.times(1)).createSocket(host, port);
    }
}
