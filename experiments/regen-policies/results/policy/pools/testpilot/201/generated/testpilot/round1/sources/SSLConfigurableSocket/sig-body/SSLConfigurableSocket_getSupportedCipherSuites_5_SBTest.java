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
        // Arrange: create a mock SSLSocket that returns a known cipher suite array
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: create the SSLConfigurableSocket wrapper and invoke the method under test
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);
        String[] actualCipherSuites = socket.getSupportedCipherSuites();

        // Assert: the returned array should be exactly the one supplied by the delegate
        assertArrayEquals("The supported cipher suites should match the delegate's array",
                expectedCipherSuites, actualCipherSuites);

        // Verify that the delegate's method was called exactly once
        Mockito.verify(mockDelegate, Mockito.times(1)).getSupportedCipherSuites();
    }
}
