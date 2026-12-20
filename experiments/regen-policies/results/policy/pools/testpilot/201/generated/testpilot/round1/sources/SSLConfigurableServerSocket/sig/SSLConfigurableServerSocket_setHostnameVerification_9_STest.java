package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.IOException;

/**
 * Tests for {@link SSLConfigurableServerSocket#setHostnameVerification(boolean)}.
 * The test verifies that the internal {@code verifyHostname} flag is updated
 * correctly when the method is invoked.
 */
public class SSLConfigurableServerSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Create a server socket bound to an ephemeral port (0). This will create a real
        // SSLServerSocket but we only need the SSLConfigurableServerSocket instance.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0);
        try {
            // First, enable hostname verification and assert the internal flag is true.
            socket.setHostnameVerification(true);
            Field verifyField = SSLConfigurableServerSocket.class.getDeclaredField("verifyHostname");
            verifyField.setAccessible(true);
            boolean flagValue = (boolean) verifyField.get(socket);
            assertTrue("verifyHostname should be true after enabling verification", flagValue);

            // Now, disable hostname verification and assert the internal flag is false.
            socket.setHostnameVerification(false);
            flagValue = (boolean) verifyField.get(socket);
            assertFalse("verifyHostname should be false after disabling verification", flagValue);
        } finally {
            // Ensure the socket is closed to free the bound port.
            socket.close();
        }
    }
}
