package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 * The test verifies that the call is correctly delegated to the underlying
 * {@link SSLServerSocket} instance.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock delegate and the wrapper under test
        SSLServerSocket mockDelegate = mock(SSLServerSocket.class);
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };

        // Act: invoke the method under test
        socket.setEnabledCipherSuites(expectedSuites);

        // Assert: verify that the delegate received the exact same array
        verify(mockDelegate, times(1)).setEnabledCipherSuites(expectedSuites);
    }
}
