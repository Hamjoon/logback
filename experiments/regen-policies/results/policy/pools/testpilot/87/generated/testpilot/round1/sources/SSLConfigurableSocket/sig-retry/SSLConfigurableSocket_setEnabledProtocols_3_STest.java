package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLConfigurableSocket_setEnabledProtocols_3_STest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create a real (but unconnected) SSLSocket instance to satisfy the
        //    constructor of SSLConfigurableSocket.
        // -----------------------------------------------------------------
        SSLSocket underlying = (SSLSocket) SSLContext.getDefault()
                                                    .getSocketFactory()
                                                    .createSocket();

        // Create the wrapper socket instance
        SSLConfigurableSocket socket = new SSLConfigurableSocket(underlying);

        // -----------------------------------------------------------------
        // 2) Normal usage – set a non‑null array of protocols
        // -----------------------------------------------------------------
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        socket.setEnabledProtocols(protocols);

        // Use reflection to read the private field that stores the value
        Field enabledProtocolsField = SSLConfigurableSocket.class
                .getDeclaredField("enabledProtocols");
        enabledProtocolsField.setAccessible(true);
        String[] storedProtocols = (String[]) enabledProtocolsField.get(socket);

        // Verify that the stored array matches the one we passed
        assertArrayEquals(
                "The enabled protocols should be stored exactly as supplied",
                protocols, storedProtocols);

        // -----------------------------------------------------------------
        // 3) Edge case – set null (the implementation is expected to clear the field)
        // -----------------------------------------------------------------
        socket.setEnabledProtocols(null);
        storedProtocols = (String[]) enabledProtocolsField.get(socket);
        assertNull("Setting null should clear the enabledProtocols field", storedProtocols);
    }
}
