package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws IOException {
        // Arrange – create a mock for the underlying SSLServerSocket
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Act – create the configurable socket using the mock and invoke setNeedClientAuth
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(mockSslSocket);
        configurableSocket.setNeedClientAuth(true);
        configurableSocket.setNeedClientAuth(false);

        // Assert – verify that the underlying SSLServerSocket received the correct calls
        Mockito.verify(mockSslSocket, Mockito.times(1)).setNeedClientAuth(true);
        Mockito.verify(mockSslSocket, Mockito.times(1)).setNeedClientAuth(false);
    }
}
