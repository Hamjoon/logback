package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

public class SSLConfigurableSocket_setNeedClientAuth_7_SBTest {

    @Test
    public void testSetNeedClientAuth() {
        // Arrange: create a mock SSLSocket that will act as the delegate
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);

        // SSLConfigurableSocket is expected to have a constructor that accepts the delegate socket
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);

        // Act & Assert: verify that the delegate receives the correct call for true
        socket.setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(true);

        // Act & Assert: verify that the delegate receives the correct call for false
        socket.setNeedClientAuth(false);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }
}
