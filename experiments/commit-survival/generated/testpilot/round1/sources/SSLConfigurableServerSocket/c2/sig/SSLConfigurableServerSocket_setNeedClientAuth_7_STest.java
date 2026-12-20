package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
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

        // By default, getNeedClientAuth returns false; we will program it to return the value
        // we set via the mock so that the wrapper can reflect the change.
        Mockito.when(mockDelegate.getNeedClientAuth()).thenReturn(false);

        // Construct the SSLConfigurableServerSocket with the mocked delegate.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Verify initial state is false.
        assertThat(socket.getNeedClientAuth(), is(false));

        // Invoke the method under test.
        socket.setNeedClientAuth(true);

        // Verify that the delegate's setNeedClientAuth was called with the correct argument.
        Mockito.verify(mockDelegate).setNeedClientAuth(true);

        // Simulate the delegate now returning true for getNeedClientAuth().
        Mockito.when(mockDelegate.getNeedClientAuth()).thenReturn(true);

        // The wrapper should now report true.
        assertThat(socket.getNeedClientAuth(), is(true));

        // Reset the mock and test the opposite direction.
        Mockito.reset(mockDelegate);
        Mockito.when(mockDelegate.getNeedClientAuth()).thenReturn(true);
        socket.setNeedClientAuth(false);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
        Mockito.when(mockDelegate.getNeedClientAuth()).thenReturn(false);
        assertThat(socket.getNeedClientAuth(), is(false));
    }
}
