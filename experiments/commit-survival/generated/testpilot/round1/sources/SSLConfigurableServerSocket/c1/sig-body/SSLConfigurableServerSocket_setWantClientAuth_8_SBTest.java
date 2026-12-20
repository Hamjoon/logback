package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setWantClientAuth_8_SBTest {

    @Test
    public void testSetWantClientAuth() {
        // Arrange: create a mock delegate and the wrapper socket
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Act & Assert: true value
        socket.setWantClientAuth(true);
        Mockito.verify(mockDelegate, Mockito.times(1)).setWantClientAuth(true);

        // Act & Assert: false value
        socket.setWantClientAuth(false);
        Mockito.verify(mockDelegate, Mockito.times(1)).setWantClientAuth(false);
    }
}
