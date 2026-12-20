package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 * The test creates a concrete instance of {@link SSLConfigurableSocket}
 * (using an anonymous subclass if the class is abstract), invokes the
 * setter with both {@code true} and {@code false} and verifies that the
 * internal {@code hostnameVerification} flag is updated accordingly.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a concrete instance – SSLConfigurableSocket is abstract in
        // Logback, so we provide a minimal anonymous subclass.
        SSLConfigurableSocket socket = new SSLConfigurableSocket() {
            // The abstract class defines a single abstract method getSocket().
            // For the purpose of this test the implementation can return null.
            @Override
            public java.net.Socket getSocket() {
                return null;
            }
        };

        // Access the private field that stores the flag.
        Field flagField = SSLConfigurableSocket.class.getDeclaredField("hostnameVerification");
        flagField.setAccessible(true);

        // 1. Verify the default value (Logback defaults it to false).
        assertFalse("Default hostnameVerification should be false",
                (Boolean) flagField.get(socket));

        // 2. Set the flag to true and verify.
        socket.setHostnameVerification(true);
        assertTrue("hostnameVerification should be true after setting true",
                (Boolean) flagField.get(socket));

        // 3. Set the flag back to false and verify.
        socket.setHostnameVerification(false);
        assertFalse("hostnameVerification should be false after setting false",
                (Boolean) flagField.get(socket));
    }
}
