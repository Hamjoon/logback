package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.InetAddress;

/**
 * Test for {@link SSLConfigurableServerSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Arrange – create mocks for the factory and the underlying SSLServerSocket
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // The factory must return the mocked socket when asked to create a server socket.
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt(),
                                                    Mockito.anyInt(),
                                                    Mockito.isNull(InetAddress.class)))
               .thenReturn(mockSocket);

        // Act – instantiate the SSLConfigurableServerSocket with the mocked factory.
        // The constructor (port, backlog, bindAddr, factory) is used; values are irrelevant because
        // the socket is mocked.
        SSLConfigurableServerSocket serverSocket =
                new SSLConfigurableServerSocket(0, 0, null, mockFactory);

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
