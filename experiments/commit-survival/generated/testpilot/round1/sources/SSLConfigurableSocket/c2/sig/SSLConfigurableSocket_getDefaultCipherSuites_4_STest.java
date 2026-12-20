package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Arrange – create a mock SSLSocket that returns a known cipher suite array
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        String[] expectedSuites = new String[] { "TLS_FAKE_CIPHER_1", "TLS_FAKE_CIPHER_2" };
        Mockito.when(mockSslSocket.getEnabledCipherSuites()).thenReturn(expectedSuites);

        // Create a concrete instance of the (normally) concrete SSLConfigurableSocket.
        // If the class is abstract, an anonymous subclass will satisfy the compiler.
        SSLConfigurableSocket socket = new SSLConfigurableSocket() {
            // No additional behaviour required for this test.
        };

        // Inject the mock SSLSocket into the private field 'sslSocket' via reflection.
        Field sslSocketField = SSLConfigurableSocket.class.getDeclaredField("sslSocket");
        sslSocketField.setAccessible(true);
        sslSocketField.set(socket, mockSslSocket);

        // Act – invoke the method under test
        String[] actualSuites = socket.getDefaultCipherSuites();

        // Assert – the method should return the exact array supplied by the mock
        assertNotNull("Returned cipher suite array must not be null", actualSuites);
        assertThat("Returned cipher suite array length", actualSuites.length, Matchers.is(expectedSuites.length));
        assertArrayEquals("Returned cipher suites should match the mocked values", expectedSuites, actualSuites);
    }
}
