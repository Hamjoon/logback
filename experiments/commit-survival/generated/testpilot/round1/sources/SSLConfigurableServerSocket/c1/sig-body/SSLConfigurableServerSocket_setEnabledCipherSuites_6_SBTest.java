package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 * The test verifies that the call is delegated to the underlying {@link SSLServerSocket}
 * with exactly the same array instance.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() {
        // Arrange: create a mock delegate and the wrapper under test
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // The cipher suites we want to enable
        String[] expectedSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Act: invoke the method under test
        socket.setEnabledCipherSuites(expectedSuites);

        // Assert: verify that the delegate received the exact same array
        Mockito.verify(mockDelegate).setEnabledCipherSuites(Mockito.eq(expectedSuites));
    }
}
