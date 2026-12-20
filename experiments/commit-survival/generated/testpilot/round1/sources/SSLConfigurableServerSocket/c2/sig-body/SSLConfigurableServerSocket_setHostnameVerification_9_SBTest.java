package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLConfigurableServerSocket#setHostnameVerification(boolean)}.
 * The method is a no‑op for server sockets, so the test only verifies that
 * it can be invoked without side effects or exceptions.
 */
public class SSLConfigurableServerSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a real instance of the class (or a mock that calls real methods)
        // Using CALLS_REAL_METHODS allows us to avoid dealing with the constructor
        // while still exercising the actual implementation of setHostnameVerification.
        SSLConfigurableServerSocket socket = Mockito.mock(
                SSLConfigurableServerSocket.class,
                Mockito.CALLS_REAL_METHODS);

        // The method should accept both true and false without throwing.
        socket.setHostnameVerification(true);
        socket.setHostnameVerification(false);

        // Since the implementation is a no‑op, the socket's state should remain unchanged.
        // For example, the client‑auth flags are still at their default values.
        assertFalse("needClientAuth should remain false", socket.getNeedClientAuth());
        assertFalse("wantClientAuth should remain false", socket.getWantClientAuth());

        // No further verification is required – the absence of an exception is the
        // primary assertion for a no‑op method.
    }
}
