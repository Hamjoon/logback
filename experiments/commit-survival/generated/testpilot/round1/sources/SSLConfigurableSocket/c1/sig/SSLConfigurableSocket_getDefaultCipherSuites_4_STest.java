package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLContext;
import java.lang.reflect.Constructor;

/**
 * Test class for {@link SSLConfigurableSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Use reflection to obtain a no‑arg constructor (it may be non‑public)
        Constructor<SSLConfigurableSocket> ctor = SSLConfigurableSocket.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SSLConfigurableSocket socket = ctor.newInstance();

        // Invoke the method under test
        String[] defaultSuites = socket.getDefaultCipherSuites();

        // Basic sanity checks
        assertNotNull("The returned array must not be null", defaultSuites);
        assertTrue("The returned array must contain at least one cipher suite", defaultSuites.length > 0);

        // Verify that the socket reports the same default suites as the underlying SSLContext
        String[] factorySuites = SSLContext.getDefault()
                                            .getSocketFactory()
                                            .getDefaultCipherSuites();

        assertArrayEquals("Default cipher suites should match those provided by the default SSLContext",
                         factorySuites, defaultSuites);
    }
}
