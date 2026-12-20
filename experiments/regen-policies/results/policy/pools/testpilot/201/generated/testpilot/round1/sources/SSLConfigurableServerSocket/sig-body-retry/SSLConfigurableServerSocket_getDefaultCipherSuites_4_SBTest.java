package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getDefaultCipherSuites_4_SBTest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Arrange: mock the delegate SSLServerSocket to return a known cipher suite array
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: create the SSLConfigurableServerSocket with the mocked delegate
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualCipherSuites = socket.getDefaultCipherSuites();

        // Assert: the method should return exactly what the delegate provides
        assertArrayEquals(
                "Default cipher suites should match the delegate's enabled cipher suites",
                expectedCipherSuites,
                actualCipherSuites);
    }
}
