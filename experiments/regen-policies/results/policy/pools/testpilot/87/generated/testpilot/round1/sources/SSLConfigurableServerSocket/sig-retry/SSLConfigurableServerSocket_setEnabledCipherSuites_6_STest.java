package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests the {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])} method.
 * The test replaces the internal {@code SSLServerSocket} with a Mockito mock and verifies
 * that the call is delegated correctly.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock SSLServerSocket that will receive the delegated call.
        SSLServerSocket mockUnderlying = Mockito.mock(SSLServerSocket.class);

        // The only public constructor of SSLConfigurableServerSocket expects an
        // SSLServerSocket, so we pass the mock directly.
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(mockUnderlying);

        // The implementation stores the socket in a private field named "serverSocket".
        // Replace that field with the mock to be absolutely sure the same instance is used.
        Field serverSocketField = SSLConfigurableServerSocket.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(configurableSocket, mockUnderlying);

        // Define the cipher suites we want to enable.
        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Act: invoke the method under test.
        configurableSocket.setEnabledCipherSuites(expectedSuites);

        // Assert: verify that the underlying SSLServerSocket received the same array.
        Mockito.verify(mockUnderlying).setEnabledCipherSuites(expectedSuites);
    }
}
