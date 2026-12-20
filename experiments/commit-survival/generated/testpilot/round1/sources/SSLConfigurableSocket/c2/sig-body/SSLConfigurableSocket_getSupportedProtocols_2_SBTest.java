package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;

/**
 * Test for {@link SSLConfigurableSocket#getSupportedProtocols()}.
 */
public class SSLConfigurableSocket_getSupportedProtocols_2_SBTest {

    @Test
    public void testGetSupportedProtocols() {
        // Arrange: create a mock SSLSocket that returns a known protocol list
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Act: instantiate the SSLConfigurableSocket with the mock and invoke the method
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);
        String[] actualProtocols = socket.getSupportedProtocols();

        // Assert: the returned array should be exactly the one supplied by the delegate
        assertArrayEquals("Supported protocols should be delegated correctly",
                expectedProtocols, actualProtocols);

        // Verify that the delegate's method was indeed called
        Mockito.verify(mockDelegate).getSupportedProtocols();
    }
}
