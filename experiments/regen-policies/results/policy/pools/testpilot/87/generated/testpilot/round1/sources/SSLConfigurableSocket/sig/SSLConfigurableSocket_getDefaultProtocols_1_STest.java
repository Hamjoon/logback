package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultProtocols()}.
 *
 * The contract of {@code getDefaultProtocols()} is that it returns a non‑null,
 * non‑empty array of protocol names supported by the underlying SSL implementation.
 * The method should also return a fresh copy on each invocation (i.e. callers
 * cannot mutate internal state by modifying the returned array).
 */
public class SSLConfigurableSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() throws IOException {
        // Arrange: create a socket instance. The no‑arg constructor is sufficient
        // for exercising the default‑protocol logic.
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // Act: retrieve the default protocols twice.
        String[] firstCall = socket.getDefaultProtocols();
        String[] secondCall = socket.getDefaultProtocols();

        // Assert: the result must never be null.
        assertNotNull("Default protocols array should not be null", firstCall);

        // Assert: the array must contain at least one protocol name.
        assertTrue("Default protocols array should contain at least one entry",
                firstCall.length > 0);

        // Assert: each element should be a non‑empty string.
        for (String protocol : firstCall) {
            assertNotNull("Protocol name should not be null", protocol);
            assertFalse("Protocol name should not be empty", protocol.isEmpty());
        }

        // Assert: a fresh copy is returned on each call (no shared reference).
        assertNotSame("Each call should return a new array instance", firstCall, secondCall);
        // Mutating the first array must not affect the second.
        firstCall[0] = "MUTATED_PROTOCOL";
        assertNotEquals("Mutating the first array must not affect the second",
                "MUTATED_PROTOCOL", secondCall[0]);
    }
}
