package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Arrange: create a real SSLSocket (unconnected) and a mocked SSLConfiguration
        SSLSocket sslSocket = (SSLSocket) SSLContext.getDefault()
                                                    .getSocketFactory()
                                                    .createSocket();
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);

        // The class under test wraps the SSLSocket
        SSLConfigurableSocket sslConfigurableSocket = new SSLConfigurableSocket(sslSocket, mockConfig);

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
