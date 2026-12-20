package ch.qos.logback.core.net.ssl;

// ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket
// public String[] getSupportedProtocols()
// public String[] getSupportedProtocols() {
//         return delegate.getSupportedProtocols();
//     }

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import javax.net.ssl.SSLServerSocket;

public class SSLConfigurableServerSocket_getSupportedProtocols_2_SBTest {

    @Test
    public void testGetSupportedProtocols() throws IOException {
        // Arrange: create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Act: instantiate the SSLConfigurableServerSocket with the mocked delegate
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualProtocols = socket.getSupportedProtocols();

        // Assert: the returned array should be exactly the one from the delegate
        assertArrayEquals("Supported protocols should be delegated correctly",
                expectedProtocols, actualProtocols);
    }
}
