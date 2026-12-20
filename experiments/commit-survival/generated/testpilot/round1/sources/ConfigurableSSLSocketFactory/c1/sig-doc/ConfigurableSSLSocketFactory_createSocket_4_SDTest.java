package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.net.Socket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SDTest {

    /**
     * A thin subclass that lets us inject a mocked {@link SSLContext}.
     */
    private static final class TestableConfigurableSSLSocketFactory extends ConfigurableSSLSocketFactory {
        private final SSLContext sslContext;

        TestableConfigurableSSLSocketFactory(SSLContext sslContext) {
            this.sslContext = sslContext;
        }

        @Override
        protected SSLContext getSSLContext() {
            return sslContext;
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

        SSLContext mockContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);

        ConfigurableSSLSocketFactory factory = new TestableConfigurableSSLSocketFactory(mockContext);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        assertSame("The socket returned by createSocket should be the one supplied by the mocked SSLSocketFactory",
                mockSocket, result);
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);
    }
}
