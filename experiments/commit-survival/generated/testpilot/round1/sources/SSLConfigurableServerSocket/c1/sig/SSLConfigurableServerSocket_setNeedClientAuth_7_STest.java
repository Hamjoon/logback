package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws IOException {
        // Arrange – create mocks for the underlying SSLServerSocket and its factory
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt(),
                                                    Mockito.anyInt(),
                                                    Mockito.<InetAddress>any()))
               .thenReturn(mockSslSocket);

        // Act – create the configurable socket and invoke setNeedClientAuth
        SSLConfigurableServerSocket configurableSocket =
                new SSLConfigurableServerSocket(0, 0, null, mockFactory);

        // first call with true
        configurableSocket.setNeedClientAuth(true);
        // second call with false
        configurableSocket.setNeedClientAuth(false);

        // Assert – verify that the underlying SSLServerSocket received the correct calls
        Mockito.verify(mockSslSocket, Mockito.times(1)).setNeedClientAuth(true);
        Mockito.verify(mockSslSocket, Mockito.times(1)).setNeedClientAuth(false);
    }
}
