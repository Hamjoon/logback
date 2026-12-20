package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 *
 * The original test used non‑existent setter/getter methods on
 * {@link SSLParametersConfiguration} and {@link SSLConfiguration}.  To keep the
 * test independent of the exact public API we set and read the fields via
 * reflection.  This works for all versions of Logback where the fields are
 * present (they are private members of the classes).
 */
public class SSLConfiguration_setParameters_2_STest {

    /** Helper to set a private field via reflection. */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to read a private field via reflection. */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testSetParameters() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a fully‑populated SSLParametersConfiguration instance
        // --------------------------------------------------------------------
        SSLParametersConfiguration params = new SSLParametersConfiguration();

        setField(params, "keyStore", "myKeystore");
        setField(params, "keyStorePassword", "keystorePass");
        setField(params, "trustStore", "myTruststore");
        setField(params, "trustStorePassword", "truststorePass");
        setField(params, "protocol", "TLSv1.2");
        setField(params, "provider", "SunJSSE");
        setField(params, "ciphers", new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        setField(params, "protocols", new String[] { "TLSv1.2", "TLSv1.3" });
        setField(params, "verifyHostName", true);
        setField(params, "trustAll", false);

        // --------------------------------------------------------------------
        // 2. Apply the parameters to a fresh SSLConfiguration instance
        // --------------------------------------------------------------------
        SSLConfiguration cfg = new SSLConfiguration();
        cfg.setParameters(params);

        // --------------------------------------------------------------------
        // 3. Verify that every property has been copied correctly
        // --------------------------------------------------------------------
        assertEquals("myKeystore", getField(cfg, "keyStore"));
        assertEquals("keystorePass", getField(cfg, "keyStorePassword"));
        assertEquals("myTruststore", getField(cfg, "trustStore"));
        assertEquals("truststorePass", getField(cfg, "trustStorePassword"));
        assertEquals("TLSv1.2", getField(cfg, "protocol"));
        assertEquals("SunJSSE", getField(cfg, "provider"));
        assertArrayEquals(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" },
                (String[]) getField(cfg, "ciphers"));
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" },
                (String[]) getField(cfg, "protocols"));
        assertTrue((Boolean) getField(cfg, "verifyHostName"));
        assertFalse((Boolean) getField(cfg, "trustAll"));
    }
}
