package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Test for {@link SSLConfigurableServerSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_SBTest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Arrange: create a mock delegate that returns a known cipher suite array.
        String[] expectedCipherSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: instantiate the SSLConfigurableServerSocket with the mocked delegate
        // and invoke the method under test.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        String[] actualCipherSuites = socket.getSupportedCipherSuites();

        // Assert: the returned array matches the stubbed value and the delegate method was called.
        assertArrayEquals("The cipher suites returned should match the delegate's value",
                          expectedCipherSuites, actualCipherSuites);
        Mockito.verify(mockDelegate).getSupportedCipherSuites();
    }
}
