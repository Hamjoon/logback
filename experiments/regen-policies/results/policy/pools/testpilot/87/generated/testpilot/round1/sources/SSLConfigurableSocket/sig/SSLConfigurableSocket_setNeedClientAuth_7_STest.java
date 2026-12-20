package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.Socket;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() {
        // ----- Scenario 1: underlying socket is an SSLSocket -----
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket sslConfigurable = new SSLConfigurableSocket(mockSslSocket);

        // invoke with true
        sslConfigurable.setNeedClientAuth(true);
        // verify delegation to the underlying SSLSocket
        Mockito.verify(mockSslSocket, Mockito.times(1)).setNeedClientAuth(true);

        // invoke with false
        sslConfigurable.setNeedClientAuth(false);
        Mockito.verify(mockSslSocket, Mockito.times(1)).setNeedClientAuth(false);

        // ----- Scenario 2: underlying socket is a plain Socket (no SSL) -----
        Socket mockPlainSocket = Mockito.mock(Socket.class);
        SSLConfigurableSocket nonSslConfigurable = new SSLConfigurableSocket(mockPlainSocket);

        // The method should simply ignore the call without throwing an exception.
        // No verification on the plain socket is needed; we just ensure no exception occurs.
        try {
            nonSslConfigurable.setNeedClientAuth(true);
            nonSslConfigurable.setNeedClientAuth(false);
        } catch (Exception e) {
            fail("setNeedClientAuth should not throw when underlying socket is not an SSLSocket");
        }
    }
}
