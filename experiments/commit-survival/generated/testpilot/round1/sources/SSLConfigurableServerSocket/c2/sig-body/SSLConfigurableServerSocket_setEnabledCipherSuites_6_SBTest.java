package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock delegate and the wrapper socket
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Act: set a specific list of cipher suites
        String[] suites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        socket.setEnabledCipherSuites(suites);

        // Assert: verify that the delegate received the exact same array
        Mockito.verify(mockDelegate).setEnabledCipherSuites(suites);
    }
}
