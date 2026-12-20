package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

public class SSLConfigurableSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() throws Exception {
        // Create an instance of the class under test.
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // -----------------------------------------------------------------
        // 1. When the internal SSLSocket has not been set, the method should
        //    return null (the current Logback implementation behaves this way).
        // -----------------------------------------------------------------
        assertNull("Supported protocols should be null when no SSLSocket is configured",
                socket.getSupportedProtocols());

        // -----------------------------------------------------------------
        // 2. Inject a mocked SSLSocket that returns a known protocol array.
        // -----------------------------------------------------------------
        SSLSocket mockSsl = Mockito.mock(SSLSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockSsl.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Use reflection to set the private 'sslSocket' field.
        Field sslSocketField = SSLConfigurableSocket.class.getDeclaredField("sslSocket");
        sslSocketField.setAccessible(true);
        sslSocketField.set(socket, mockSsl);

        // Invoke the method under test.
        String[] actualProtocols = socket.getSupportedProtocols();

        // Verify that the returned array matches the stubbed value.
        assertNotNull("Supported protocols should not be null after SSLSocket injection", actualProtocols);
        assertArrayEquals("Supported protocols array differs from expected", expectedProtocols, actualProtocols);
        // Additional Hamcrest check for readability.
        assertThat(actualProtocols, Matchers.arrayContainingInAnyOrder(expectedProtocols));
    }
}
