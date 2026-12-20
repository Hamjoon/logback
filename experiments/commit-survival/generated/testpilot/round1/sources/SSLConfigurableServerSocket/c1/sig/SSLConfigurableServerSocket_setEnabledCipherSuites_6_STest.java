package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

/**
 * Test for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 * The test verifies that the supplied cipher suite array is delegated to the
 * underlying {@link SSLServerSocket}.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws IOException {
        // Arrange: mock the SSLServerSocket and its factory
        SSLServerSocket mockSslSocket = mock(SSLServerSocket.class);
        SSLServerSocketFactory mockFactory = mock(SSLServerSocketFactory.class);
        when(mockFactory.createServerSocket(anyInt(), anyInt(), any(InetAddress.class)))
                .thenReturn(mockSslSocket);

        // Act: create the configurable socket and set cipher suites
        SSLConfigurableServerSocket configurableSocket =
                new SSLConfigurableServerSocket(0, 0, null, mockFactory);

        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        configurableSocket.setEnabledCipherSuites(expectedSuites);

        // Assert: the underlying SSLServerSocket received the same array
        verify(mockSslSocket, times(1)).setEnabledCipherSuites(expectedSuites);
    }
}
