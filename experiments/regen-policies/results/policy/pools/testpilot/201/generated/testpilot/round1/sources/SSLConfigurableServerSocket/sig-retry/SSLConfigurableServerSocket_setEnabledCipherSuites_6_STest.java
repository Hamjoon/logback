package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 * The test verifies that the call is delegated to the underlying {@link SSLServerSocket}
 * when it is present.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock SSLServerSocket
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Create the SSLConfigurableServerSocket using the mock (package‑private ctor)
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(mockSslSocket);

        // Define a sample cipher suite array
        String[] expectedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };

        // Act: invoke the method under test
        serverSocket.setEnabledCipherSuites(expectedSuites);

        // Assert: verify that the underlying SSLServerSocket received the same call
        Mockito.verify(mockSslSocket, Mockito.times(1)).setEnabledCipherSuites(expectedSuites);
    }
}
