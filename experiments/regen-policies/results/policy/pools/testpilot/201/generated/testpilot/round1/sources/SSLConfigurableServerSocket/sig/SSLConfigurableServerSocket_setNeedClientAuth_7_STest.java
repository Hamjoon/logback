package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws IOException {
        // Create a server socket bound to an arbitrary free port.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0);

        try {
            // By default the flag should be false.
            assertFalse("needClientAuth should be false by default", socket.getNeedClientAuth());

            // Enable client authentication.
            socket.setNeedClientAuth(true);
            assertTrue("needClientAuth should be true after setting to true", socket.getNeedClientAuth());

            // Disable client authentication again.
            socket.setNeedClientAuth(false);
            assertFalse("needClientAuth should be false after setting to false", socket.getNeedClientAuth());
        } finally {
            // Ensure the socket is closed even if an assertion fails.
            socket.close();
        }
    }
}
