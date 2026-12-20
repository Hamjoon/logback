package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 * The test verifies that the call is delegated to the underlying {@link SSLServerSocket}
 * when it is present.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a real SSLConfigurableServerSocket (port 0 = any free port)
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(0);

        // Create a mock SSLServerSocket and inject it via reflection
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        Field sslField = SSLConfigurableServerSocket.class.getDeclaredField("sslServerSocket");
        sslField.setAccessible(true);
        sslField.set(serverSocket, mockSslSocket);

        // Define a sample cipher suite array
        String[] expectedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };

        // Act: invoke the method under test
        serverSocket.setEnabledCipherSuites(expectedSuites);

        // Assert: verify that the underlying SSLServerSocket received the same call
        Mockito.verify(mockSslSocket, Mockito.times(1)).setEnabledCipherSuites(expectedSuites);
    }
}
