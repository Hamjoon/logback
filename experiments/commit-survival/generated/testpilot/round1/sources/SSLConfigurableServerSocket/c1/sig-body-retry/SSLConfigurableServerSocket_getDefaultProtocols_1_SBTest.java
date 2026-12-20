package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLServerSocket;

public class SSLConfigurableServerSocket_getDefaultProtocols_1_SBTest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockDelegate = org.mockito.Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        org.mockito.Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);

        // Instantiate SSLConfigurableServerSocket using the constructor that accepts the delegate
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Act: invoke the method under test
        String[] actualProtocols = socket.getDefaultProtocols();

        // Assert: the returned array should match the mock's enabled protocols
        assertArrayEquals(
                "The default protocols should be delegated correctly",
                expectedProtocols,
                actualProtocols);
    }
}
