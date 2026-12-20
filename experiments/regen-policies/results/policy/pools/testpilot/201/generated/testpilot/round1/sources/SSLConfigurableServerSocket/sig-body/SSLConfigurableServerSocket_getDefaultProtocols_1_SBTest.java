package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#getDefaultProtocols()}.
 */
public class SSLConfigurableServerSocket_getDefaultProtocols_1_SBTest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Arrange: mock the delegate SSLServerSocket
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);

        // Act: create the configurable socket and invoke the method under test
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualProtocols = socket.getDefaultProtocols();

        // Assert: the returned array must be exactly the delegate's enabled protocols
        assertArrayEquals("Default protocols should match delegate's enabled protocols",
                expectedProtocols, actualProtocols);
    }
}
