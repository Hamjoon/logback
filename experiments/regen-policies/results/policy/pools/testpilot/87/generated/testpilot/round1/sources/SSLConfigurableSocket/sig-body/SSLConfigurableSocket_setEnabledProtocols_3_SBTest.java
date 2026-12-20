package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledProtocols(String[])}.
 * The test verifies that the call is correctly delegated to the underlying
 * {@link SSLSocket} instance.
 */
public class SSLConfigurableSocket_setEnabledProtocols_3_SBTest {

    @Test
    public void testSetEnabledProtocols() {
        // Arrange: create a mock SSLSocket that will receive the delegated call
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);

        // The SSLConfigurableSocket class in Logback has a constructor that
        // accepts the underlying socket (the delegate).  Use that constructor
        // to inject the mock.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);

        // Define the protocols we want to enable
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test
        socket.setEnabledProtocols(expectedProtocols);

        // Assert: verify that the delegate's setEnabledProtocols method was called
        // with exactly the same array instance (or an equal array).  Mockito's
        // eq matcher works for array reference equality, which is sufficient here.
        Mockito.verify(mockDelegate).setEnabledProtocols(Mockito.eq(expectedProtocols));
    }
}
