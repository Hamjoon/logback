package ch.qos.logback.core.net.ssl;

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
        // Create a mock that calls real methods; this avoids needing a concrete
        // constructor while still exercising the actual implementation.
        SSLConfigurableServerSocket socket = Mockito.mock(
                SSLConfigurableServerSocket.class,
                Mockito.CALLS_REAL_METHODS);

        // The method should accept both true and false without throwing.
        socket.setHostnameVerification(true);
        socket.setHostnameVerification(false);

        // No exception means the no‑op behaved as expected.
        // As an additional sanity check we verify that the mock is still of the
        // expected type.
        assertTrue(socket instanceof SSLConfigurableServerSocket);
    }
}
