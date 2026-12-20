package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import java.io.IOException;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLConfigurableServerSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        SSLConfigurableServerSocket serverSocket = null;
        try {
            // bind to an arbitrary free port
            serverSocket = new SSLConfigurableServerSocket(0);

            // Access the private field that stores the hostname‑verification flag
            Field verifyField = SSLConfigurableServerSocket.class.getDeclaredField("verifyHostname");
            verifyField.setAccessible(true);

            // Default value should be false (as per Logback's implementation)
            assertFalse("Hostname verification should be disabled by default",
                    (Boolean) verifyField.get(serverSocket));

            // Enable hostname verification and verify the internal state changes
            serverSocket.setHostnameVerification(true);
            assertTrue("Hostname verification should be enabled after setting true",
                    (Boolean) verifyField.get(serverSocket));

            // Disable hostname verification again and verify
            serverSocket.setHostnameVerification(false);
            assertFalse("Hostname verification should be disabled after setting false",
                    (Boolean) verifyField.get(serverSocket));
        } finally {
            if (serverSocket != null) {
                try {
                    serverSocket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
