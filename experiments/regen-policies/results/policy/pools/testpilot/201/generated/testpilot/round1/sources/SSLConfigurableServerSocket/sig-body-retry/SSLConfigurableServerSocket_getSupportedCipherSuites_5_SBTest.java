package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Test that {@link SSLConfigurableServerSocket#getSupportedCipherSuites()}
 * correctly delegates to the underlying {@link SSLServerSocket}.
 */
public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_SBTest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Mock the underlying SSLServerSocket.
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expected = new String[] { "TLS_FAKE_CIPHER_1", "TLS_FAKE_CIPHER_2" };
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);

        // Create the SSLConfigurableServerSocket with the mocked delegate.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Exercise the method under test.
        String[] actual = socket.getSupportedCipherSuites();

        // Verify the result matches the stubbed value.
        assertArrayEquals("Supported cipher suites should be delegated", expected, actual);

        // Ensure the delegate's method was invoked exactly once.
        Mockito.verify(mockDelegate, Mockito.times(1)).getSupportedCipherSuites();
    }
}
