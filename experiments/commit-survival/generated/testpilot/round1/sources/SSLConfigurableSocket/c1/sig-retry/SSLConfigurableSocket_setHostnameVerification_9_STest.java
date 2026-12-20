package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 * The test creates a concrete {@link SSLConfigurableSocket} instance using a
 * real (but unconnected) {@link SSLSocket} obtained from the default
 * {@link SSLSocketFactory}, invokes the setter with both {@code true} and
 * {@code false} and verifies that the internal {@code hostnameVerification}
 * flag is updated accordingly.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Obtain an (unconnected) SSLSocket from the default factory.
        SSLSocket underlying = (SSLSocket) SSLSocketFactory.getDefault().createSocket();

        // Create the SSLConfigurableSocket that wraps the SSLSocket.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(underlying);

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
