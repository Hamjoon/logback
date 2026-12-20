package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setWantClientAuth_8_SBTest {

    @Test
    public void testSetWantClientAuth() {
        // Arrange: create a mock SSLSocket that will act as the delegate.
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);

        // SSLConfigurableSocket wraps the delegate; use the constructor that accepts a Socket.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);

        // Act & Assert: first with true
        socket.setWantClientAuth(true);
        Mockito.verify(mockDelegate, Mockito.times(1)).setWantClientAuth(true);

        // Act & Assert: then with false
        socket.setWantClientAuth(false);
        Mockito.verify(mockDelegate, Mockito.times(1)).setWantClientAuth(false);
    }
}
