package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.lang.reflect.Field;

public class SSLConfigurableServerSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() throws IOException {
        // Create a server socket bound to an arbitrary free port
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(0);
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
            serverSocket.close();
        }
    }
}
