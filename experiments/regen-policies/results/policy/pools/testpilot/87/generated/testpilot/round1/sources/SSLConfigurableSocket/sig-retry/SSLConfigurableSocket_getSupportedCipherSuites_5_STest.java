package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;
import java.net.Socket;

/**
 * Tests for {@link SSLConfigurableSocket#getSupportedCipherSuites()}.
 *
 * The original test tried to use a no‑arg constructor that does not exist.
 * This version discovers a suitable constructor via reflection and supplies
 * a minimal {@link Socket} instance when required.
 */
public class SSLConfigurableSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain a constructor that can be used to instantiate the class.
        // -----------------------------------------------------------------
        Constructor<SSLConfigurableSocket> ctor = findInstantiableConstructor();

        // -----------------------------------------------------------------
        // 2. Create an instance using the discovered constructor.
        // -----------------------------------------------------------------
        SSLConfigurableSocket socket = instantiateSocket(ctor);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        String[] suites = socket.getSupportedCipherSuites();

        // -----------------------------------------------------------------
        // 4. Basic sanity checks – the method must never return null and must
        //    contain at least one suite.
        // -----------------------------------------------------------------
        assertNotNull("Supported cipher suites must not be null", suites);
        assertThat("Supported cipher suites array should contain at least one element",
                suites.length, Matchers.greaterThan(0));

        // -----------------------------------------------------------------
        // 5. Each entry should be a non‑empty, non‑null string.
        // -----------------------------------------------------------------
        for (String suite : suites) {
            assertNotNull("Cipher suite entry must not be null", suite);
            assertFalse("Cipher suite entry must not be empty", suite.isEmpty());
        }
    }

    /**
     * Finds a constructor that can be used to create an {@link SSLConfigurableSocket}
     * instance. Preference is given to a constructor that accepts a {@link Socket}
     * argument; if none is found, the first declared constructor is returned.
     */
    @SuppressWarnings("unchecked")
    private Constructor<SSLConfigurableSocket> findInstantiableConstructor() throws NoSuchMethodException {
        // Look for a constructor that takes a java.net.Socket (the most common case)
        for (Constructor<?> c : SSLConfigurableSocket.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && Socket.class.isAssignableFrom(params[0])) {
                return (Constructor<SSLConfigurableSocket>) c;
            }
        }
        // Fallback: use the first declared constructor (may have other parameters)
        Constructor<?>[] all = SSLConfigurableSocket.class.getDeclaredConstructors();
        if (all.length == 0) {
            throw new NoSuchMethodException("No constructors found for SSLConfigurableSocket");
        }
        return (Constructor<SSLConfigurableSocket>) all[0];
    }

    /**
     * Instantiates an {@link SSLConfigurableSocket} using the supplied constructor.
     * If the constructor expects a {@link Socket}, a fresh, unconnected {@link Socket}
     * instance is supplied; otherwise {@code null} values are used for all parameters.
     */
    private SSLConfigurableSocket instantiateSocket(Constructor<SSLConfigurableSocket> ctor) throws Exception {
        ctor.setAccessible(true);
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            if (Socket.class.isAssignableFrom(paramTypes[i])) {
                args[i] = new Socket();               // a minimal, unconnected socket
            } else {
                args[i] = null;                       // best‑effort placeholder
            }
        }
        return ctor.newInstance(args);
    }
}
