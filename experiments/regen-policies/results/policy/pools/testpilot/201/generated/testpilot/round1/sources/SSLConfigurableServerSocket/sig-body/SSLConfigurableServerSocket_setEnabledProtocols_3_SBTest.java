package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledProtocols(String[])}.
 */
public class SSLConfigurableServerSocket_setEnabledProtocols_3_SBTest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket that will act as the delegate.
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // The SSLConfigurableServerSocket class in Logback has a constructor that
        // accepts the underlying ServerSocket (or SSLServerSocket) as a delegate.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test.
        socket.setEnabledProtocols(expectedProtocols);

        // Assert: verify that the delegate received the same call with the same array.
        Mockito.verify(mockDelegate).setEnabledProtocols(expectedProtocols);
    }
}
