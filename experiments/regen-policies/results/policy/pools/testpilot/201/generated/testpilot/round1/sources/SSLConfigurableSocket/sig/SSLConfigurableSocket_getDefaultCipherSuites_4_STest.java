package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import java.net.Socket;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Arrange: create a socket wrapper with mocked dependencies
        Socket mockSocket = Mockito.mock(Socket.class);
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);
        SSLConfigurableSocket sslConfigurableSocket = new SSLConfigurableSocket(mockSocket, mockConfig);

        // Act: obtain the default cipher suites from the instance under test
        String[] actualCipherSuites = sslConfigurableSocket.getDefaultCipherSuites();

        // Assert: the result must be non‑null and must match the JVM's default cipher suites
        assertNotNull("Default cipher suites should not be null", actualCipherSuites);
        String[] expectedCipherSuites = SSLContext.getDefault()
                                                  .getSocketFactory()
                                                  .getDefaultCipherSuites();
        assertArrayEquals("Cipher suites should match the SSLContext defaults",
                          expectedCipherSuites, actualCipherSuites);
    }
}
