package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLConfigurableSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() {
        // Instantiate SSLConfigurableSocket via reflection in case the default constructor is not public
        SSLConfigurableSocket socket;
        try {
            java.lang.reflect.Constructor<SSLConfigurableSocket> ctor =
                    SSLConfigurableSocket.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            socket = ctor.newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate SSLConfigurableSocket", e);
        }

        // First call – basic sanity checks
        String[] protocols = socket.getDefaultProtocols();
        assertNotNull("Default protocols should not be null", protocols);
        assertTrue("Default protocols array should not be empty", protocols.length > 0);
        for (String p : protocols) {
            assertNotNull("Protocol entry should not be null", p);
            assertFalse("Protocol entry should not be empty", p.isEmpty());
        }

        // Preserve a copy of the original result
        String[] originalCopy = protocols.clone();

        // Mutate the returned array and verify that a subsequent call is unaffected
        if (protocols.length > 0) {
            protocols[0] = "MODIFIED_PROTOCOL";
        }
        String[] protocolsAfterMutation = socket.getDefaultProtocols();

        // The socket must return a defensive copy – the mutated value must not appear
        assertNotEquals("Returned array should be a defensive copy, not reflect external mutation",
                "MODIFIED_PROTOCOL", protocolsAfterMutation[0]);

        // The content of a fresh call must be equal to the original (unmodified) content
        assertArrayEquals("Subsequent call should return the same protocols as the first call",
                originalCopy, protocolsAfterMutation);
    }
}
