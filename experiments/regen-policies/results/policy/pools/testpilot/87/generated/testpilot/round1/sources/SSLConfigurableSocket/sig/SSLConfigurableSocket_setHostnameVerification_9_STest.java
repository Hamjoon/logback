package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 * The test verifies that the internal {@code hostnameVerification} flag is
 * correctly updated when the setter is invoked.  The flag is accessed via
 * reflection because the class does not expose a public getter.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create an instance of the class under test.
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // Obtain the private field that stores the flag.
        Field flagField = SSLConfigurableSocket.class.getDeclaredField("hostnameVerification");
        flagField.setAccessible(true);

        // Verify default value (should be false according to Logback source).
        assertFalse("Default hostnameVerification should be false", (Boolean) flagField.get(socket));

        // Set to true and verify.
        socket.setHostnameVerification(true);
        assertTrue("hostnameVerification should be true after setting true",
                (Boolean) flagField.get(socket));

        // Set back to false and verify.
        socket.setHostnameVerification(false);
        assertFalse("hostnameVerification should be false after setting false",
                (Boolean) flagField.get(socket));
    }
}
