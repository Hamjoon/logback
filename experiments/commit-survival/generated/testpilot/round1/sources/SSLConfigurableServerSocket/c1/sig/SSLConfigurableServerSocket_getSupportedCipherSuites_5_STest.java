package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Test for {@link SSLConfigurableServerSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Arrange: create a mock SSLServerSocket and stub its getSupportedCipherSuites()
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_FAKE_1_WITH_AES_128_CBC_SHA",
                "TLS_FAKE_2_WITH_AES_256_GCM_SHA384"
        };
        Mockito.when(mockSslSocket.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: create the SSLConfigurableServerSocket with the mock and invoke the method under test
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(mockSslSocket);
        String[] actualCipherSuites = serverSocket.getSupportedCipherSuites();

        // Assert: the returned array should be exactly the one supplied by the mock
        assertArrayEquals("Supported cipher suites should be delegated to the underlying SSLServerSocket",
                expectedCipherSuites, actualCipherSuites);
    }
}
