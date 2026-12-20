package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link SSLConfigurableSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Use reflection to obtain a no‑arg constructor (the class does not expose a public one)
        Constructor<SSLConfigurableSocket> ctor = SSLConfigurableSocket.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SSLConfigurableSocket socket = ctor.newInstance();

        // Invoke the method under test
        String[] suites = socket.getSupportedCipherSuites();

        // Basic sanity checks – the method must never return null and must contain at least one suite
        assertNotNull("Supported cipher suites must not be null", suites);
        assertThat("Supported cipher suites array should contain at least one element",
                suites.length, Matchers.greaterThan(0));

        // Each entry should be a non‑empty, non‑null string
        for (String suite : suites) {
            assertNotNull("Cipher suite entry must not be null", suite);
            assertFalse("Cipher suite entry must not be empty", suite.isEmpty());
        }
    }
}
