package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultProtocols()}.
 */
public class SSLConfigurableSocket_getDefaultProtocols_1_SBTest {

    @Test
    public void testGetDefaultProtocols() {
        // Arrange: mock an SSLSocket that returns a predefined protocol list
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(expected);

        // Act: create the SSLConfigurableSocket with the mocked delegate and invoke the method
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);
        String[] actual = socket.getDefaultProtocols();

        // Assert: the method should return exactly what the delegate provides
        assertArrayEquals("Default protocols should match the delegate's enabled protocols",
                expected, actual);
    }
}
