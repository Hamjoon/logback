package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLConfigurableSocket_setEnabledProtocols_3_STest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Create the socket instance
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // -----------------------------------------------------------------
        // 1) Normal usage – set a non‑null array of protocols
        // -----------------------------------------------------------------
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        socket.setEnabledProtocols(protocols);

        // Use reflection to read the private field that stores the value
        Field enabledProtocolsField = SSLConfigurableSocket.class.getDeclaredField("enabledProtocols");
        enabledProtocolsField.setAccessible(true);
        String[] storedProtocols = (String[]) enabledProtocolsField.get(socket);

        // Verify that the stored array matches the one we passed
        assertArrayEquals("The enabled protocols should be stored exactly as supplied",
                protocols, storedProtocols);

        // -----------------------------------------------------------------
        // 2) Edge case – set null (the implementation is expected to clear the field)
        // -----------------------------------------------------------------
        socket.setEnabledProtocols(null);
        storedProtocols = (String[]) enabledProtocolsField.get(socket);
        assertNull("Setting null should clear the enabledProtocols field", storedProtocols);
    }
}
