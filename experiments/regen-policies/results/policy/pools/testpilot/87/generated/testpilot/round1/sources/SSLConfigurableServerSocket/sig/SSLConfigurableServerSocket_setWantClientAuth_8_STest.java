package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Create a mock SSLServerSocket – the delegate that the wrapper will forward to.
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Build the wrapper around the mock delegate.
        SSLConfigurableServerSocket wrapper = new SSLConfigurableServerSocket(mockSslSocket);

        // --------------------------------------------------------------------
        // 1. Enable client‑auth request.
        // --------------------------------------------------------------------
        wrapper.setWantClientAuth(true);

        // Verify that the call was delegated to the underlying SSLServerSocket.
        Mockito.verify(mockSslSocket).setWantClientAuth(true);

        // The wrapper should now report that it wants client authentication.
        assertTrue("Wrapper should report wantClientAuth == true after enabling it",
                wrapper.getWantClientAuth());

        // --------------------------------------------------------------------
        // 2. Disable client‑auth request.
        // --------------------------------------------------------------------
        wrapper.setWantClientAuth(false);

        // Verify that the delegate received the disabling call.
        Mockito.verify(mockSslSocket).setWantClientAuth(false);

        // The wrapper should now report that it does not want client authentication.
        assertFalse("Wrapper should report wantClientAuth == false after disabling it",
                wrapper.getWantClientAuth());
    }
}
