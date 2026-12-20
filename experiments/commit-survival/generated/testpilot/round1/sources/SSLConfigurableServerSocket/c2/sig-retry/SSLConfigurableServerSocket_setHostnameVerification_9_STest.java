package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLConfigurableServerSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a real SSLServerSocket bound to an arbitrary free port
        SSLServerSocket underlying = (SSLServerSocket) SSLServerSocketFactory.getDefault()
                .createServerSocket(0);
        // Wrap it with the Logback configurable socket
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(underlying);
        try {
            // Access the private field that stores the hostname‑verification flag
            Field verifyField = SSLConfigurableServerSocket.class.getDeclaredField("verifyHostname");
            verifyField.setAccessible(true);

            // The default value should be false
            assertFalse("Default hostname verification should be false",
                    (Boolean) verifyField.get(socket));

            // Enable hostname verification and verify the internal state changes
            socket.setHostnameVerification(true);
            assertTrue("Hostname verification should be true after setting to true",
                    (Boolean) verifyField.get(socket));

            // Disable hostname verification and verify the internal state changes back
            socket.setHostnameVerification(false);
            assertFalse("Hostname verification should be false after setting to false",
                    (Boolean) verifyField.get(socket));
        } finally {
            // Close the underlying SSLServerSocket to free the port
            underlying.close();
        }
    }
}
