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
        SSLServerSocket delegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(delegate.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Act: instantiate the wrapper and invoke the method under test
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(delegate);
        String[] actualProtocols = socket.getSupportedProtocols();

        // Assert: the wrapper should return exactly what the delegate provides
        assertArrayEquals("The supported protocols should be delegated unchanged",
                expectedProtocols, actualProtocols);
    }
}
