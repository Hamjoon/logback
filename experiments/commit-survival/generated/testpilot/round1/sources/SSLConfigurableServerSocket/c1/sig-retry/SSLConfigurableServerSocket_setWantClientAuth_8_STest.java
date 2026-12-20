package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Test for {@link SSLConfigurableServerSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Arrange – create a mock for the underlying SSLServerSocket
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // Act – instantiate the SSLConfigurableServerSocket with the mocked socket.
        // The constructor that accepts an SSLServerSocket is used.
        SSLConfigurableServerSocket serverSocket =
                new SSLConfigurableServerSocket(mockSocket);

        // First call: enable client authentication
        serverSocket.setWantClientAuth(true);
        // Verify that the underlying SSLServerSocket received the call with the correct argument.
        Mockito.verify(mockSocket, Mockito.times(1)).setWantClientAuth(true);

        // Second call: disable client authentication
        serverSocket.setWantClientAuth(false);
        // Verify that the underlying SSLServerSocket received the call with the correct argument.
        Mockito.verify(mockSocket, Mockito.times(1)).setWantClientAuth(false);

        // No other interactions should have occurred on the mock.
        Mockito.verifyNoMoreInteractions(mockSocket);
    }
}
