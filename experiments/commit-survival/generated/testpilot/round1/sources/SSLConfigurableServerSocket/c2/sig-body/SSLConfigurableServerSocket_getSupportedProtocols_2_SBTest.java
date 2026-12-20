// Use this package and copy the imports your test needs.
package ch.qos.logback.core.net.ssl;

// ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket
// public String[] getSupportedProtocols()
// public String[] getSupportedProtocols() {
//         return delegate.getSupportedProtocols();
//     }
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetAddress;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

public class SSLConfigurableServerSocket_getSupportedProtocols_2_SBTest {

    @Test
    public void testGetSupportedProtocols() throws IOException {
        // Arrange: create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Arrange: mock a factory that supplies the mock delegate
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockFactory.createServerSocket(
                Mockito.anyInt(),
                Mockito.anyInt(),
                Mockito.any(InetAddress.class)))
                .thenReturn(mockDelegate);

        // Act: instantiate the SSLConfigurableServerSocket with the mocked factory
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0, 0, null, mockFactory);
        String[] actualProtocols = socket.getSupportedProtocols();

        // Assert: the returned array should be exactly the one from the delegate
        assertArrayEquals("Supported protocols should be delegated correctly", expectedProtocols, actualProtocols);
    }
}
