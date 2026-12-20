package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() {
        // ----- case: underlying socket is an SSLSocket -----
        SSLSocket mockSslSocket = mock(SSLSocket.class);
        SSLConfigurableSocket sslConfigurable = new SSLConfigurableSocket(mockSslSocket);

        // invoke with true
        sslConfigurable.setWantClientAuth(true);
        // verify that the delegate SSLSocket received the call
        verify(mockSslSocket, times(1)).setWantClientAuth(true);

        // invoke with false
        sslConfigurable.setWantClientAuth(false);
        // verify that the delegate SSLSocket received the call
        verify(mockSslSocket, times(1)).setWantClientAuth(false);
    }
}
