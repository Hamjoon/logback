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

        // SSLConfigurableSocket has a constructor that accepts the delegate socket.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);

        // Act & Assert: verify that the call is delegated correctly for both true and false.
        socket.setWantClientAuth(true);
        Mockito.verify(mockDelegate).setWantClientAuth(true);

        socket.setWantClientAuth(false);
        Mockito.verify(mockDelegate).setWantClientAuth(false);
    }
}
