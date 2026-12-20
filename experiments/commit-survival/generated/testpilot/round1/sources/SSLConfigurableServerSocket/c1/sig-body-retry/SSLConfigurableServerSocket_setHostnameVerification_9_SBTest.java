package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.lang.reflect.Field;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Test that {@link SSLConfigurableServerSocket#setHostnameVerification(boolean)} can be
 * called without side‑effects. The test creates a real {@link SSLServerSocket},
 * wraps it with {@link SSLConfigurableServerSocket}, invokes the method with both
 * {@code true} and {@code false}, and then checks that the socket remains bound,
 * not closed and that no internal hostname‑verification flag is introduced.
 */
public class SSLConfigurableServerSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() throws IOException {
        // Create a real SSLServerSocket bound to an arbitrary free port
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        SSLServerSocket sslServerSocket = (SSLServerSocket) factory.createServerSocket(0);

        // Wrap it with the Logback class under test
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(sslServerSocket);
        try {
            // The method should accept both true and false without throwing any exception
            serverSocket.setHostnameVerification(true);
            serverSocket.setHostnameVerification(false);

            // Verify that the socket is still bound and not closed after the calls
            assertTrue("Socket should be bound after setting hostname verification", serverSocket.isBound());
            assertFalse("Socket should not be closed after setting hostname verification", serverSocket.isClosed());

            // The implementation does nothing, so there should be no field that stores the flag
            boolean hasHostnameFlag = false;
            for (Field f : SSLConfigurableServerSocket.class.getDeclaredFields()) {
                if (f.getName().toLowerCase().contains("hostname")) {
                    hasHostnameFlag = true;
                    break;
                }
            }
            assertFalse("SSLConfigurableServerSocket should not retain a hostname verification flag", hasHostnameFlag);
        } finally {
            // Ensure resources are released
            serverSocket.close();
        }
    }
}
