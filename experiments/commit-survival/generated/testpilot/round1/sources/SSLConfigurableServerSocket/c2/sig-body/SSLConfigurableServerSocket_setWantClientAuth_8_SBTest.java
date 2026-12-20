package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setWantClientAuth_8_SBTest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Arrange: create a mock SSLServerSocket that will receive the delegation call
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // The SSLConfigurableServerSocket under test delegates to the mock
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Act & Assert: verify that the delegate receives the correct boolean value
        socket.setWantClientAuth(true);
        Mockito.verify(mockDelegate, Mockito.times(1)).setWantClientAuth(true);

        socket.setWantClientAuth(false);
        Mockito.verify(mockDelegate, Mockito.times(1)).setWantClientAuth(false);
    }
}
