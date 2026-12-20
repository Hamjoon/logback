package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

public class SSLConfigurableServerSocket_getDefaultProtocols_1_SBTest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket and define its enabled protocols
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);

        // Act: create the SSLConfigurableServerSocket with the mock delegate and invoke the method
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualProtocols = socket.getDefaultProtocols();

        // Assert: the returned protocols should match the delegate's enabled protocols
        assertArrayEquals("The default protocols should be delegated correctly",
                expectedProtocols, actualProtocols);
    }
}
