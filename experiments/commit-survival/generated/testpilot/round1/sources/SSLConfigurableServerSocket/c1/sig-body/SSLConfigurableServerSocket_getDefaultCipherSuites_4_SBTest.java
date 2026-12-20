package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

public class SSLConfigurableServerSocket_getDefaultCipherSuites_4_SBTest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Arrange: create a mock delegate that returns a known cipher suite array
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedCipherSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);

        // Create the SSLConfigurableServerSocket instance (assumes a no‑arg constructor)
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket();

        // Inject the mock delegate via reflection
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(socket, mockDelegate);

        // Act: invoke the method under test
        String[] actualCipherSuites = socket.getDefaultCipherSuites();

        // Assert: the returned array should be exactly the one provided by the mock delegate
        assertArrayEquals("The default cipher suites should be delegated correctly",
                expectedCipherSuites, actualCipherSuites);
    }
}
