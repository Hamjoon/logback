package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Test for {@link SSLConfigurableServerSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Arrange: create a mock SSLServerSocket and wrap it
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket wrapper = new SSLConfigurableServerSocket(mockSslSocket);

        // Act & Assert: enable client authentication
        wrapper.setWantClientAuth(true);
        Mockito.verify(mockSslSocket).setWantClientAuth(true);

        // Act & Assert: disable client authentication
        wrapper.setWantClientAuth(false);
        Mockito.verify(mockSslSocket).setWantClientAuth(false);
    }
}
