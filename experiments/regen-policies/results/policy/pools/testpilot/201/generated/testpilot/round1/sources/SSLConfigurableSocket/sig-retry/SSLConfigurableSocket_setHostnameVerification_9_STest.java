package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a minimal SSLSocket instance required by the constructor.
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, null, null);
        SSLSocket underlyingSocket = (SSLSocket) sslContext.getSocketFactory().createSocket();

        // Create an instance of the class under test using the SSLSocket.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(underlyingSocket);

        // Access the private field that stores the hostname‑verification flag.
        Field hostnameVerificationField = SSLConfigurableSocket.class
                .getDeclaredField("hostnameVerification");
        hostnameVerificationField.setAccessible(true);

        // By default the flag should be false.
        assertFalse("Default hostnameVerification should be false",
                (Boolean) hostnameVerificationField.get(socket));

        // Enable hostname verification and verify the internal state.
        socket.setHostnameVerification(true);
        assertTrue("hostnameVerification should be true after setting to true",
                (Boolean) hostnameVerificationField.get(socket));

        // Disable hostname verification and verify again.
        socket.setHostnameVerification(false);
        assertFalse("hostnameVerification should be false after setting to false",
                (Boolean) hostnameVerificationField.get(socket));
    }
}
