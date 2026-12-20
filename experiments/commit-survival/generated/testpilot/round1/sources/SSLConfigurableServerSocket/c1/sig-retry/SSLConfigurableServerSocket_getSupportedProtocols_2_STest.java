package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableServerSocket#getSupportedProtocols()}.
 */
public class SSLConfigurableServerSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() throws Exception {
        // 1. Create an instance with a null SSLServerSocket (the constructor expects an SSLServerSocket)
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(null);

        // 2. When no SSLServerSocket is configured the method should return null
        assertNull("Supported protocols should be null when SSLServerSocket is not set",
                socket.getSupportedProtocols());

        // 3. Prepare a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockSsl = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockSsl.getSupportedProtocols()).thenReturn(expectedProtocols);

        // 4. Inject the mock into the private field 'sslServerSocket' via reflection
        Field sslField = SSLConfigurableServerSocket.class.getDeclaredField("sslServerSocket");
        sslField.setAccessible(true);
        sslField.set(socket, mockSsl);

        // 5. Verify that getSupportedProtocols() now delegates to the mock and returns the expected array
        String[] actual = socket.getSupportedProtocols();
        assertNotNull("Supported protocols should not be null after SSLServerSocket is set", actual);
        // Use Hamcrest matcher to compare array contents irrespective of order
        assertThat("Supported protocols should match the mock's return value",
                actual, Matchers.arrayContainingInAnyOrder(expectedProtocols));
    }
}
