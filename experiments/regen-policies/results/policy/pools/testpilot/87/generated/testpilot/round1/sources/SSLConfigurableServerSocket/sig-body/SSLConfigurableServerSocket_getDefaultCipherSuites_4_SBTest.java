package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

public class SSLConfigurableServerSocket_getDefaultCipherSuites_4_SBTest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Arrange: create a mock SSLServerSocket that returns a known cipher suite array
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: instantiate the SSLConfigurableServerSocket with the mock delegate
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualCipherSuites = socket.getDefaultCipherSuites();

        // Assert: the returned array should be exactly the one provided by the delegate
        assertArrayEquals("Cipher suites should match the delegate's enabled suites",
                expectedCipherSuites, actualCipherSuites);
    }
}
