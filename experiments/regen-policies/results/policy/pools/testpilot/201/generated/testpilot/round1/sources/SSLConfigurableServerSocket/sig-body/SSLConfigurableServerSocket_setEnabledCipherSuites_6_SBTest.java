package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 * Verifies that the call is correctly delegated to the underlying {@link SSLServerSocket}.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock SSLServerSocket and the wrapper under test
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Define a sample cipher suite array
        String[] expectedSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Act: invoke the method under test
        socket.setEnabledCipherSuites(expectedSuites);

        // Assert: verify that the delegate received the exact same array
        Mockito.verify(mockDelegate).setEnabledCipherSuites(expectedSuites);
    }
}
