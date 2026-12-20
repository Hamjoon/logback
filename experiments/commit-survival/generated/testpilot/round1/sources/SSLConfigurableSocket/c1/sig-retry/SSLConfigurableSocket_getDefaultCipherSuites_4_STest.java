package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLContext;
import java.lang.reflect.Constructor;

/**
 * Test class for {@link SSLConfigurableSocket#getDefaultCipherSuites()}.
 *
 * The original test tried to use a no‑arg constructor that does not exist.
 * This version discovers the first declared constructor (whatever its signature
 * is) and supplies {@code null} for all its parameters.  All constructors of
 * {@code SSLConfigurableSocket} accept reference types, so passing {@code null}
 * is safe for the purpose of exercising {@code getDefaultCipherSuites()} which
 * does not depend on any instance state.
 */
public class SSLConfigurableSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Find a constructor (any) and make it accessible.
        Constructor<?>[] constructors = SSLConfigurableSocket.class.getDeclaredConstructors();
        assertTrue("SSLConfigurableSocket must have at least one constructor", constructors.length > 0);

        Constructor<?> ctor = constructors[0];
        ctor.setAccessible(true);

        // Prepare an argument array filled with nulls – all parameters are reference types.
        Object[] args = new Object[ctor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            args[i] = null;
        }

        // Instantiate the socket.
        SSLConfigurableSocket socket = (SSLConfigurableSocket) ctor.newInstance(args);

        // Invoke the method under test.
        String[] defaultSuites = socket.getDefaultCipherSuites();

        // Basic sanity checks.
        assertNotNull("The returned array must not be null", defaultSuites);
        assertTrue("The returned array must contain at least one cipher suite", defaultSuites.length > 0);

        // Verify that the socket reports the same default suites as the underlying SSLContext.
        String[] factorySuites = SSLContext.getDefault()
                                            .getSocketFactory()
                                            .getDefaultCipherSuites();

        assertArrayEquals(
                "Default cipher suites should match those provided by the default SSLContext",
                factorySuites,
                defaultSuites
        );
    }
}
