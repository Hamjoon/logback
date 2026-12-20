package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Create a mock SSLServerSocket that will act as the delegate.
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // Construct the SSLConfigurableServerSocket with the mocked delegate.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Invoke the method under test with 'true' and verify delegation.
        socket.setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(true);

        // Reset the mock to test the opposite direction.
        Mockito.reset(mockDelegate);
        socket.setNeedClientAuth(false);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }
}
