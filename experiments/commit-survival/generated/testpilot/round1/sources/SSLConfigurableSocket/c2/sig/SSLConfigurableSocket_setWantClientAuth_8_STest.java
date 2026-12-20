package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.net.Socket;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() {
        // ----- case 1: underlying socket is an SSLSocket -----
        SSLSocket mockSslSocket = mock(SSLSocket.class);
        SSLConfigurableSocket sslConfigurable = new SSLConfigurableSocket(mockSslSocket);

        // invoke with true
        sslConfigurable.setWantClientAuth(true);
        // verify that the delegate SSLSocket received the call
        verify(mockSslSocket, times(1)).setWantClientAuth(true);

        // invoke with false
        sslConfigurable.setWantClientAuth(false);
        verify(mockSslSocket, times(1)).setWantClientAuth(false);

        // ----- case 2: underlying socket is a plain Socket (no SSL) -----
        Socket mockPlainSocket = mock(Socket.class);
        SSLConfigurableSocket sslConfigurablePlain = new SSLConfigurableSocket(mockPlainSocket);

        // should not throw any exception even though the socket does not support client‑auth settings
        try {
            sslConfigurablePlain.setWantClientAuth(true);
            sslConfigurablePlain.setWantClientAuth(false);
        } catch (Exception e) {
            fail("setWantClientAuth should not throw when underlying socket is not an SSLSocket");
        }

        // No interaction with SSLSocket‑specific method should have occurred
        // (the mockPlainSocket cannot be cast to SSLSocket, so nothing to verify)
    }
}
