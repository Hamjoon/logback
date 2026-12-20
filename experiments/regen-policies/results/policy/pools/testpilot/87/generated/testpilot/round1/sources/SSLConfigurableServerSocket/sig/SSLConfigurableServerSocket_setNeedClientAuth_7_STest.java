package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Create a mock SSLServerSocket – the delegate used by SSLConfigurableServerSocket
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // Instantiate the class under test with the mocked delegate
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Verify that calling setNeedClientAuth(true) forwards the call to the delegate
        socket.setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(true);

        // Verify that calling setNeedClientAuth(false) forwards the call to the delegate
        socket.setNeedClientAuth(false);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }
}
