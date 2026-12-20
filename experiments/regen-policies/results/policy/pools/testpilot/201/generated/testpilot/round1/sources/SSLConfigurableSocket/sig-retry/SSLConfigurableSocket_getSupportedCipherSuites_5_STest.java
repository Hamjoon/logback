package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

// ch.qos.logback.core.net.ssl.SSLConfigurableSocket
// public String[] getSupportedCipherSuites()
public class SSLConfigurableSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock an SSLSocket that returns a predefined list of cipher suites.
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        String[] expectedSuites = new String[] {
                "TLS_AES_128_GCM_SHA256",
                "TLS_AES_256_GCM_SHA384"
        };
        Mockito.when(mockSslSocket.getSupportedCipherSuites()).thenReturn(expectedSuites);

        // Create the SSLConfigurableSocket instance using the constructor that
        // accepts an SSLSocket.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockSslSocket);

        // ----- Act & Assert ---------------------------------------------------
        // The method should delegate to the underlying SSLSocket.
        String[] actualSuites = socket.getSupportedCipherSuites();
        assertArrayEquals(
                "Cipher suites returned should match the mock's value",
                expectedSuites,
                actualSuites
        );

        // When the internal SSLSocket is null, the method should return null.
        // Use reflection to set the private 'sslSocket' field to null.
        Field sslSocketField = SSLConfigurableSocket.class.getDeclaredField("sslSocket");
        sslSocketField.setAccessible(true);
        sslSocketField.set(socket, null);

        assertNull(
                "If no SSLSocket is configured, getSupportedCipherSuites() must return null",
                socket.getSupportedCipherSuites()
        );
    }
}
