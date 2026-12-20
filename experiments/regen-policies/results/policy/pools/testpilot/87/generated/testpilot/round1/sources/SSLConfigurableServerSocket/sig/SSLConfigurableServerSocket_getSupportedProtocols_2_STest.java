package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#getSupportedProtocols()}.
 */
public class SSLConfigurableServerSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() throws Exception {
        // Arrange – create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockSsl = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockSsl.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Act – instantiate the server socket, overriding the creation of the underlying SSLServerSocket
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0) {
            @Override
            protected SSLServerSocket createSSLServerSocket() {
                // Return the mock instead of a real SSLServerSocket
                return mockSsl;
            }
        };

        // The constructor of SSLConfigurableServerSocket will call the overridden method,
        // so the private field 'sslServerSocket' now holds our mock.

        // Exercise the method under test
        String[] actualProtocols = socket.getSupportedProtocols();

        // Assert – the returned array should be exactly the one supplied by the mock
        assertArrayEquals("Supported protocols should match the mock's value", expectedProtocols, actualProtocols);

        // Verify that the mock's method was indeed invoked
        Mockito.verify(mockSsl).getSupportedProtocols();
    }
}
