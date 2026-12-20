package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws IOException {
        // Create a real SSLServerSocket bound to an arbitrary free port.
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        SSLServerSocket delegate = (SSLServerSocket) factory.createServerSocket(0);

        // Wrap it with the Logback configurable wrapper.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(delegate);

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
