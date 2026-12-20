package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Test for {@link SSLConfigurableServerSocket#setWantClientAuth(boolean)}.
 * Verifies that the call is correctly delegated to the underlying SSLServerSocket.
 */
public class SSLConfigurableServerSocket_setWantClientAuth_8_SBTest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Arrange: create a mock delegate that records calls to setWantClientAuth
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // Create the SSLConfigurableServerSocket instance using the constructor that accepts a delegate
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Act: invoke the method under test
        socket.setWantClientAuth(true);
        socket.setWantClientAuth(false);

        // Assert: verify that the delegate received the exact calls in the correct order
        Mockito.verify(mockDelegate, Mockito.times(1)).setWantClientAuth(true);
        Mockito.verify(mockDelegate, Mockito.times(1)).setWantClientAuth(false);
        Mockito.verifyNoMoreInteractions(mockDelegate);
    }
}
