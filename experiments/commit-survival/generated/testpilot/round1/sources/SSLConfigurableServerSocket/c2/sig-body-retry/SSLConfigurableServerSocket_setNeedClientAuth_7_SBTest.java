package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 * The test verifies that the call is correctly delegated to the underlying
 * {@link SSLServerSocket} instance.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_SBTest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Arrange: create a mock SSLServerSocket that will receive the delegated call
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // Create a SSLConfigurableServerSocket instance using the constructor that
        // accepts the delegate.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Act & Assert: verify that the delegate receives the exact boolean value
        socket.setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(true);

        socket.setNeedClientAuth(false);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }
}
