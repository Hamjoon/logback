package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.net.Socket;

public class SSLConfigurableSocket_setNeedClientAuth_7_SBTest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Arrange: create a mock delegate socket
        Socket mockDelegate = Mockito.mock(Socket.class);
        // The SSLConfigurableSocket class in Logback has a constructor that accepts the delegate socket.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);

        // Act & Assert for true
        socket.setNeedClientAuth(true);
        Mockito.verify(mockDelegate, Mockito.times(1)).setNeedClientAuth(true);

        // Act & Assert for false
        socket.setNeedClientAuth(false);
        Mockito.verify(mockDelegate, Mockito.times(1)).setNeedClientAuth(false);
    }
}
