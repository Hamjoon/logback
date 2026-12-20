package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#getSupportedProtocols()}.
 */
public class SSLConfigurableServerSocket_getSupportedProtocols_2_SBTest {

    @Test
    public void testGetSupportedProtocols() throws Exception {
        // Arrange: create a mock delegate that returns a known protocol list
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        Mockito.when(mockDelegate.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Act: instantiate the configurable socket with the mock delegate
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualProtocols = socket.getSupportedProtocols();

        // Assert: the result should be exactly what the delegate returned
        assertArrayEquals("Supported protocols should be delegated correctly", expectedProtocols, actualProtocols);
    }
}
