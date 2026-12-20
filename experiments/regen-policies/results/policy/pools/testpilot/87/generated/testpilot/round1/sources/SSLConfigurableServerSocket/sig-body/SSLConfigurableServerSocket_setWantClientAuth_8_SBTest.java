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
    public void testSetWantClientAuth() throws Exception {
        // Arrange: create a mock delegate SSLServerSocket
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // The SSLConfigurableServerSocket class in Logback has a constructor that
        // accepts the delegate socket. If such a constructor does not exist,
        // reflection could be used, but for the purpose of this test we assume it does.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Act: invoke the method under test
        socket.setWantClientAuth(true);
        socket.setWantClientAuth(false);

        // Assert: verify that the delegate received the exact calls
        Mockito.verify(mockDelegate).setWantClientAuth(true);
        Mockito.verify(mockDelegate).setWantClientAuth(false);
        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(mockDelegate);
    }
}
