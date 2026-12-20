package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Arrange: create a mock SSLServerSocket and stub its getSupportedCipherSuites() method.
        SSLServerSocket mockSslServerSocket = Mockito.mock(SSLServerSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        Mockito.when(mockSslServerSocket.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: wrap the mock in SSLConfigurableServerSocket and invoke the method under test.
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(mockSslServerSocket);
        String[] actualCipherSuites = configurableSocket.getSupportedCipherSuites();

        // Assert: the returned array should be exactly the one provided by the underlying SSLServerSocket.
        assertArrayEquals("Supported cipher suites should match the underlying SSLServerSocket",
                expectedCipherSuites, actualCipherSuites);

        // Verify that the delegate method was indeed called.
        Mockito.verify(mockSslServerSocket).getSupportedCipherSuites();
    }
}
