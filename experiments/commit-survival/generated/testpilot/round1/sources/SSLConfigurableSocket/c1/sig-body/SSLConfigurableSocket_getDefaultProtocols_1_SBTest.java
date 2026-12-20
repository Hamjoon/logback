package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

public class SSLConfigurableSocket_getDefaultProtocols_1_SBTest {

    @Test
    public void testGetDefaultProtocols() {
        // Arrange: create a mock SSLSocket that returns a known protocol list
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);

        // Act: create the SSLConfigurableSocket with the mock delegate and invoke the method
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);
        String[] actualProtocols = socket.getDefaultProtocols();

        // Assert: the returned array should be exactly the one supplied by the mock
        assertArrayEquals("The default protocols should match the delegate's enabled protocols",
                expectedProtocols, actualProtocols);
    }
}
