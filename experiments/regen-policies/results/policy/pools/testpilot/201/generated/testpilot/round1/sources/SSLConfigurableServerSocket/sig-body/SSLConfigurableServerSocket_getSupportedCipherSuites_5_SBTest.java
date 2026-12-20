package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.net.ServerSocket;
import java.lang.reflect.Field;

public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_SBTest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Create a real SSLConfigurableServerSocket bound to an arbitrary free port.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0);
        try {
            // Mock the underlying delegate ServerSocket.
            ServerSocket mockDelegate = Mockito.mock(ServerSocket.class);
            String[] expected = new String[] { "TLS_FAKE_CIPHER_1", "TLS_FAKE_CIPHER_2" };
            Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);

            // Replace the private 'delegate' field with the mock.
            Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
            delegateField.setAccessible(true);
            delegateField.set(socket, mockDelegate);

            // Exercise the method under test.
            String[] actual = socket.getSupportedCipherSuites();

            // Verify the result matches the stubbed value.
            assertArrayEquals("Supported cipher suites should be delegated", expected, actual);

            // Ensure the delegate's method was invoked exactly once.
            Mockito.verify(mockDelegate, Mockito.times(1)).getSupportedCipherSuites();
        } finally {
            // Close the socket to free the port.
            socket.close();
        }
    }
}
