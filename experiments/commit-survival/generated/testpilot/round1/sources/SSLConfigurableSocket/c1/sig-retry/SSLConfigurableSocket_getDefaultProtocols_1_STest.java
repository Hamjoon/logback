package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link SSLConfigurableSocket#getDefaultProtocols()}.
 *
 * The original test tried to instantiate {@code SSLConfigurableSocket} via reflection,
 * but the class does not have an accessible no‑arg constructor.  Instead we create a
 * Mockito mock that calls real methods (CALLS_REAL_METHODS) and stub the
 * {@code getSupportedProtocols()} method, which {@code getDefaultProtocols()} relies on.
 * This allows us to verify the defensive‑copy behaviour without needing a concrete
 * socket implementation.
 */
public class SSLConfigurableSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() {
        // Create a mock that delegates to real methods
        SSLConfigurableSocket socket = Mockito.mock(SSLConfigurableSocket.class, Mockito.CALLS_REAL_METHODS);

        // Stub the method that provides the supported protocols.
        // The actual implementation of getDefaultProtocols() uses this method.
        String[] supported = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(socket.getSupportedProtocols()).thenReturn(supported);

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
        assertNotEquals(
                "Returned array should be a defensive copy, not reflect external mutation",
                "MODIFIED_PROTOCOL",
                protocolsAfterMutation[0]);

        // The content of a fresh call must be equal to the original (unmodified) content
        assertArrayEquals(
                "Subsequent call should return the same protocols as the first call",
                originalCopy,
                protocolsAfterMutation);
    }
}
