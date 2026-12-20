package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.IOException;

/**
 * Tests for {@link SSLConfigurableServerSocket#setHostnameVerification(boolean)}.
 */
public class SSLConfigurableServerSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a server socket bound to an ephemeral port.
        try (SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0)) {

            // Access the private 'verifyHostname' field via reflection.
            Field verifyField = SSLConfigurableServerSocket.class.getDeclaredField("verifyHostname");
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
        }
    }
}
