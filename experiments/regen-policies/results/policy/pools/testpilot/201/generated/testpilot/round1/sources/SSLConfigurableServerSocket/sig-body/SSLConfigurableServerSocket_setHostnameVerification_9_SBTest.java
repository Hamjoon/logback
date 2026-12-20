package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfigurableServerSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a server socket bound to an automatically assigned free port (port 0)
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(0);
        try {
            // Verify that the socket is successfully bound
            assertTrue("Socket should be bound after construction", serverSocket.isBound());

            // The method under test does nothing for a server socket; ensure it does not throw
            serverSocket.setHostnameVerification(true);
            serverSocket.setHostnameVerification(false);

            // After invoking the method, the socket should still be bound and operational
            assertTrue("Socket should remain bound after setHostnameVerification calls", serverSocket.isBound());
        } finally {
            // Clean up the socket
            serverSocket.close();
        }
    }
}
