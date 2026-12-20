package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])} method.
 * The test replaces the internal {@code ServerSocket} with a Mockito mock and verifies
 * that the call is delegated correctly.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a real SSLConfigurableServerSocket on an arbitrary free port.
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(0);
        // Create a mock that pretends to be the underlying ServerSocket (or SSLServerSocket).
        // The real class expects a ServerSocket, so we mock that type.
        java.net.ServerSocket mockUnderlying = Mockito.mock(java.net.ServerSocket.class);
        // Replace the private field that holds the real socket with our mock.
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

        // Assert: verify that the underlying socket received the same array.
        Mockito.verify(mockUnderlying).setEnabledCipherSuites(expectedSuites);
    }
}
