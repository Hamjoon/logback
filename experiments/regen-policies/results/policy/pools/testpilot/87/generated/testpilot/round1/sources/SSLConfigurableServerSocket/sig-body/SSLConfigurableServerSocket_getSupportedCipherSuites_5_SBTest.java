package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_SBTest {

    @Test
    public void testGetSupportedCipherSuites() throws IOException {
        // Arrange: mock the delegate SSLServerSocket
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        // The constructor of SSLConfigurableServerSocket queries the local port,
        // so we stub that as well.
        Mockito.when(mockDelegate.getLocalPort()).thenReturn(0);
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: create the SSLConfigurableServerSocket with the mocked delegate
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualCipherSuites = socket.getSupportedCipherSuites();

        // Assert: the method should return exactly what the delegate provides
        assertArrayEquals("Supported cipher suites should be delegated unchanged",
                expectedCipherSuites, actualCipherSuites);
    }
}
