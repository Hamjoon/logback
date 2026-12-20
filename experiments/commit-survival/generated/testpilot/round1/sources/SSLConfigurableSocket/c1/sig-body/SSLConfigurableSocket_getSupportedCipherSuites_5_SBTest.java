package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableSocket_getSupportedCipherSuites_5_SBTest {

    @Test
    public void testGetSupportedCipherSuites() {
        // Arrange: create a mock SSLSocket that returns a known cipher suite list.
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_AES_128_GCM_SHA256",
                "TLS_AES_256_GCM_SHA384"
        };
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: create the SSLConfigurableSocket with the mocked delegate and invoke the method.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);
        String[] actualCipherSuites = socket.getSupportedCipherSuites();

        // Assert: the result should be exactly the array supplied by the delegate.
        assertArrayEquals("The supported cipher suites should be delegated unchanged",
                expectedCipherSuites, actualCipherSuites);
    }
}
