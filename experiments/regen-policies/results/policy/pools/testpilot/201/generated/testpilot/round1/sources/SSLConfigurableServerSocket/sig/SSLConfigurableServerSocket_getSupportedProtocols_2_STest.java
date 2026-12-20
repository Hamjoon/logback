package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

/**
 * Tests for {@link SSLConfigurableServerSocket#getSupportedProtocols()}.
 */
public class SSLConfigurableServerSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() throws IOException {
        // Arrange: create a mock SSLServerSocket and stub its getSupportedProtocols() method.
        SSLServerSocket mockSslServerSocket = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockSslServerSocket.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Act: construct the SSLConfigurableServerSocket with the mocked SSLServerSocket.
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(mockSslServerSocket);

        // Retrieve the supported protocols via the method under test.
        String[] actualProtocols = configurableSocket.getSupportedProtocols();

        // Assert: the returned array should be exactly the one supplied by the mock.
        assertArrayEquals("Supported protocols should be delegated to the underlying SSLServerSocket",
                expectedProtocols, actualProtocols);

        // Verify that the underlying SSLServerSocket's method was indeed invoked.
        Mockito.verify(mockSslServerSocket).getSupportedProtocols();
    }
}
