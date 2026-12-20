package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocketFactory;
import java.net.Socket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SDTest {

    /**
     * A thin subclass that forwards the constructor arguments to the real
     * {@link ConfigurableSSLSocketFactory}.  No method overriding is required
     * because we can inject a mocked {@link SSLSocketFactory} directly.
     */
    private static final class TestableConfigurableSSLSocketFactory extends ConfigurableSSLSocketFactory {
        TestableConfigurableSSLSocketFactory(SSLParametersConfiguration config,
                                            SSLSocketFactory socketFactory) {
            super(config, socketFactory);
        }
    }

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        final String host = "example.com";
        final int port = 443;

        Socket mockSocket = Mockito.mock(Socket.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockFactory.createSocket(host, port)).thenReturn(mockSocket);

        // The ConfigurableSSLSocketFactory also expects an SSLParametersConfiguration.
        // For this test its behaviour is irrelevant, so we provide a mock.
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        ConfigurableSSLSocketFactory factory =
                new TestableConfigurableSSLSocketFactory(mockConfig, mockFactory);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        assertSame(
                "The socket returned by createSocket should be the one supplied by the mocked SSLSocketFactory",
                mockSocket, result);
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);
    }
}
