package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

import java.io.IOException;
import java.net.InetAddress;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests for {@link SSLConfigurableServerSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws IOException {
        // Arrange: create mocks for the factory and the underlying SSLServerSocket
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Define the cipher suites that the mock SSLServerSocket will report
        String[] expectedCipherSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        Mockito.when(mockSslSocket.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);

        // When the factory is asked to create a server socket, return the mock SSLServerSocket
        Mockito.when(mockFactory.createServerSocket(anyInt(), anyInt(), any(InetAddress.class)))
               .thenReturn(mockSslSocket);

        // Act: instantiate the SSLConfigurableServerSocket with the mocked factory
        SSLConfigurableServerSocket serverSocket =
                new SSLConfigurableServerSocket(0, 0, null, mockFactory);

        // Retrieve the default cipher suites via the method under test
        String[] actualCipherSuites = serverSocket.getDefaultCipherSuites();

        // Assert: the returned array matches the expected cipher suites
        assertArrayEquals("The default cipher suites should match those reported by the underlying SSLServerSocket",
                expectedCipherSuites, actualCipherSuites);

        // Additionally verify that the method delegates to the underlying SSLServerSocket
        Mockito.verify(mockSslSocket).getEnabledCipherSuites();
    }
}
