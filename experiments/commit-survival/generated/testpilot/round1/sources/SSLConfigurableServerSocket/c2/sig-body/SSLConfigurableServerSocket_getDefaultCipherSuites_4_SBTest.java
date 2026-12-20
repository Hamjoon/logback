package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getDefaultCipherSuites_4_SBTest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Arrange: mock the underlying SSLServerSocket to return a known cipher suite list
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: create the configurable socket with the mocked delegate and invoke the method under test
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualCipherSuites = configurableSocket.getDefaultCipherSuites();

        // Assert: the result should be exactly what the delegate returned
        assertArrayEquals("Cipher suites should match the delegate's enabled suites",
                expectedCipherSuites, actualCipherSuites);
    }
}
