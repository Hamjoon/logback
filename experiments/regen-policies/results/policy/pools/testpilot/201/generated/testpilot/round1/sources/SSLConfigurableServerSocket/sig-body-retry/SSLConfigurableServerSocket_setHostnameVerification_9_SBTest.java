package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link SSLConfigurableServerSocket#setHostnameVerification(boolean)}.
 *
 * The original test tried to instantiate {@code SSLConfigurableServerSocket}
 * with an {@code int} port, but the class only provides a constructor that
 * accepts an {@code SSLServerSocket}.  This version creates a real
 * {@code SSLServerSocket} (bound to an automatically‑assigned free port) and
 * wraps it with {@code SSLConfigurableServerSocket}.  The test then verifies
 * that the wrapper does not affect the underlying socket’s bound state and
 * that the method under test does not throw any exception.
 */
public class SSLConfigurableServerSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a real SSLServerSocket bound to a free port (port 0)
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        SSLServerSocket sslServerSocket = (SSLServerSocket) factory.createServerSocket(0);

        // Wrap it with the Logback class under test
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(sslServerSocket);
        try {
            // Verify that the underlying socket is bound after construction
            assertTrue("Socket should be bound after construction", sslServerSocket.isBound());

            // The method under test does nothing for a server socket; ensure it does not throw
            serverSocket.setHostnameVerification(true);
            serverSocket.setHostnameVerification(false);

            // After invoking the method, the underlying socket should still be bound
            assertTrue("Socket should remain bound after setHostnameVerification calls",
                    sslServerSocket.isBound());
        } finally {
            // Clean up – close the underlying SSLServerSocket (the wrapper does not expose close())
            sslServerSocket.close();
        }
    }
}
