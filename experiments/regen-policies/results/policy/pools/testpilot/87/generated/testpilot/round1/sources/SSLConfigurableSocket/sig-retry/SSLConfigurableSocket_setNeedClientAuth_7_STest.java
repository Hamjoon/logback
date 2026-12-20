package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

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

        // ----- Scenario 2: another SSLSocket mock (simulating a socket that does not
        // perform any special handling). The method should not throw an exception. -----
        SSLSocket anotherMockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket anotherConfigurable = new SSLConfigurableSocket(anotherMockSslSocket);

        try {
            anotherConfigurable.setNeedClientAuth(true);
            anotherConfigurable.setNeedClientAuth(false);
        } catch (Exception e) {
            fail("setNeedClientAuth should not throw an exception");
        }
    }
}
