package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests the {@code setHostnameVerification(boolean)} method of
 * {@link SSLConfigurableServerSocket}. The implementation is a no‑op for
 * server sockets, so the test verifies that invoking the method does not
 * throw an exception and does not cause any side‑effects on the object.
 */
public class SSLConfigurableServerSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() {
        // Create a real‑method mock so that the actual implementation of
        // setHostnameVerification (which does nothing) is executed.
        SSLConfigurableServerSocket socket =
                Mockito.mock(SSLConfigurableServerSocket.class, Mockito.CALLS_REAL_METHODS);

        // The method should accept both true and false without throwing.
        try {
            socket.setHostnameVerification(true);
            socket.setHostnameVerification(false);
        } catch (Exception e) {
            fail("setHostnameVerification threw an unexpected exception: " + e);
        }

        // Verify that the method was indeed called the expected number of times
        // and that no other interactions occurred on the mock.
        Mockito.verify(socket, Mockito.times(2))
               .setHostnameVerification(Mockito.anyBoolean());
        Mockito.verifyNoMoreInteractions(socket);
    }
}
