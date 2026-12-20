package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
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
        // Create a real SSLServerSocket bound to an ephemeral port (0)
        SSLServerSocket underlying = (SSLServerSocket) SSLServerSocketFactory.getDefault()
                .createServerSocket(0);
        // Wrap it with the Logback class under test
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(underlying);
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
            // Close the underlying SSLServerSocket to free the bound port.
            underlying.close();
        }
    }
}
