package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#getDefaultProtocols()}.
 */
public class SSLConfigurableServerSocket_getDefaultProtocols_1_SBTest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);

        // Act: create the configurable socket wrapper and invoke the method under test
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);
        String[] actualProtocols = socket.getDefaultProtocols();

        // Assert: the returned array should be exactly the one supplied by the delegate
        assertArrayEquals("The default protocols should match the delegate's enabled protocols",
                expectedProtocols, actualProtocols);

        // Verify that the delegate's method was indeed called
        Mockito.verify(mockDelegate).getEnabledProtocols();
    }
}
