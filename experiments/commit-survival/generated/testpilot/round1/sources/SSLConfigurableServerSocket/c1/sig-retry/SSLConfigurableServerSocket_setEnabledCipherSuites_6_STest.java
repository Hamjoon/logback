package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

/**
 * Test for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 * The test verifies that the supplied cipher suite array is delegated to the
 * underlying {@link SSLServerSocket}.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws IOException {
        // Arrange: mock the SSLServerSocket
        SSLServerSocket mockSslSocket = mock(SSLServerSocket.class);

        // Act: create the configurable socket using the mocked SSLServerSocket
        SSLConfigurableServerSocket configurableSocket =
                new SSLConfigurableServerSocket(mockSslSocket);

        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        configurableSocket.setEnabledCipherSuites(expectedSuites);

        // Assert: the underlying SSLServerSocket received the same array
        verify(mockSslSocket, times(1)).setEnabledCipherSuites(expectedSuites);
    }
}
