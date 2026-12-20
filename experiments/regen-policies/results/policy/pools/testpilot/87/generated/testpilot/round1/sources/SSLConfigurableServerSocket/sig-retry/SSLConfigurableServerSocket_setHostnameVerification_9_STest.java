package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLConfigurableServerSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        SSLConfigurableServerSocket serverSocket = null;
        try {
            // create a real SSLServerSocket bound to an arbitrary free port
            SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
            SSLServerSocket underlying = (SSLServerSocket) factory.createServerSocket(0);

            // wrap it with Logback's configurable socket
            serverSocket = new SSLConfigurableServerSocket(underlying);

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
            // Clean‑up: close the underlying SSLServerSocket if it was created
            if (serverSocket != null) {
                // SSLConfigurableServerSocket does not expose a close() method directly,
                // so we close the wrapped SSLServerSocket via reflection.
                try {
                    Field socketField = SSLConfigurableServerSocket.class.getDeclaredField("serverSocket");
                    socketField.setAccessible(true);
                    SSLServerSocket underlying = (SSLServerSocket) socketField.get(serverSocket);
                    if (underlying != null && !underlying.isClosed()) {
                        underlying.close();
                    }
                } catch (NoSuchFieldException ignored) {
                    // If the internal field name changes, we simply skip explicit close.
                }
            }
        }
    }
}
