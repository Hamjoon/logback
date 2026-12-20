package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableSocket_getDefaultCipherSuites_4_SBTest {

    @Test
    public void testGetDefaultCipherSuites() {
        // Arrange: create a mock SSLSocket that returns a known cipher suite array
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: create the SSLConfigurableSocket with the mocked delegate and invoke the method
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);
        String[] actualCipherSuites = socket.getDefaultCipherSuites();

        // Assert: the returned array should be exactly the one supplied by the delegate
        assertArrayEquals("The default cipher suites should match the delegate's enabled cipher suites",
                expectedCipherSuites, actualCipherSuites);
    }
}
