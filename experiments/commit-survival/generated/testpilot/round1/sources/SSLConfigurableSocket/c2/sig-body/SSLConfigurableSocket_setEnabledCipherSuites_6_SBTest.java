package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledCipherSuites(String[])}.
 * The test verifies that the call is delegated to the underlying socket.
 */
public class SSLConfigurableSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() {
        // Arrange: create a mock SSLSocket and wrap it
        SSLSocket mockDelegate = mock(SSLSocket.class);
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);

        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };

        // Act: invoke the method under test
        socket.setEnabledCipherSuites(expectedSuites);

        // Assert: the delegate received the exact same array
        verify(mockDelegate, times(1)).setEnabledCipherSuites(expectedSuites);
        verifyNoMoreInteractions(mockDelegate);
    }
}
