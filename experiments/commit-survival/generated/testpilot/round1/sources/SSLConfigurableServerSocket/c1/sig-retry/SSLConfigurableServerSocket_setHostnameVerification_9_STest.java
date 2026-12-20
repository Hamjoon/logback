package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.lang.reflect.Field;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests for {@link SSLConfigurableServerSocket#setHostnameVerification(boolean)}.
 */
public class SSLConfigurableServerSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a real SSLServerSocket bound to an ephemeral port.
        SSLServerSocket underlying = (SSLServerSocket) SSLServerSocketFactory.getDefault()
                .createServerSocket(0);
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(underlying);
        try {
            // Access the private 'verifyHostname' field via reflection.
            Field verifyField = SSLConfigurableServerSocket.class
                    .getDeclaredField("verifyHostname");
            verifyField.setAccessible(true);

            // The default value should be false.
            assertFalse("verifyHostname should be false by default",
                    verifyField.getBoolean(socket));

            // Enable hostname verification and verify the field is updated.
            socket.setHostnameVerification(true);
            assertTrue("verifyHostname should be true after enabling",
                    verifyField.getBoolean(socket));

            // Disable hostname verification again and verify.
            socket.setHostnameVerification(false);
            assertFalse("verifyHostname should be false after disabling",
                    verifyField.getBoolean(socket));
        } finally {
            // Clean up resources.
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            try {
                underlying.close();
            } catch (IOException ignored) {
            }
        }
    }
}
