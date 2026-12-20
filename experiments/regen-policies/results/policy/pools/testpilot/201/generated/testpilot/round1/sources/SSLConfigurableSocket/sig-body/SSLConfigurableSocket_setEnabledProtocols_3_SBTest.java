package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledProtocols(String[])}.
 */
public class SSLConfigurableSocket_setEnabledProtocols_3_SBTest {

    @Test
    public void testSetEnabledProtocols() {
        // Arrange: create a mock delegate socket and the SSLConfigurableSocket wrapper.
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket sslSocket = new SSLConfigurableSocket(mockDelegate);

        // Define the protocols we want to enable.
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test.
        sslSocket.setEnabledProtocols(expectedProtocols);

        // Assert: verify that the delegate's setEnabledProtocols method was called with the same array.
        Mockito.verify(mockDelegate).setEnabledProtocols(expectedProtocols);
    }
}
