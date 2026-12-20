package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLConfigurableServerSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a server socket bound to an arbitrary free port
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0);
        try {
            // Access the private field that stores the hostname‑verification flag
            Field verifyField = SSLConfigurableServerSocket.class.getDeclaredField("verifyHostname");
            verifyField.setAccessible(true);

            // The default value should be false
            assertFalse("Default hostname verification should be false", (Boolean) verifyField.get(socket));

            // Enable hostname verification and verify the internal state changes
            socket.setHostnameVerification(true);
            assertTrue("Hostname verification should be true after setting to true", (Boolean) verifyField.get(socket));

            // Disable hostname verification and verify the internal state changes back
            socket.setHostnameVerification(false);
            assertFalse("Hostname verification should be false after setting to false", (Boolean) verifyField.get(socket));
        } finally {
            // Ensure the socket is closed to free the port
            socket.close();
        }
    }
}
