package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.security.NoSuchAlgorithmException;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#getSupportedProtocols()}.
 */
public class SSLConfigurableSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() throws Exception {
        // Obtain a real SSLSocket from the default SSLContext.
        SSLContext ctx = SSLContext.getDefault();
        SSLSocket sslSocket = (SSLSocket) ctx.getSocketFactory().createSocket();

        // Create the SSLConfigurableSocket using the no‑arg constructor.
        SSLConfigurableSocket configurable = new SSLConfigurableSocket();

        // Inject the real SSLSocket into the private field that SSLConfigurableSocket delegates to.
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(configurable, sslSocket);

        // Exercise the method under test.
        String[] supported = configurable.getSupportedProtocols();

        // Verify the result is sensible.
        assertNotNull("Supported protocols array must not be null", supported);
        assertTrue("Supported protocols array must contain at least one entry", supported.length > 0);

        // At least one of the supported protocols should be a TLS protocol.
        boolean hasTls = false;
        for (String protocol : supported) {
            if (protocol != null && protocol.startsWith("TLS")) {
                hasTls = true;
                break;
            }
        }
        assertTrue("There should be at least one TLS protocol reported as supported", hasTls);
    }
}
