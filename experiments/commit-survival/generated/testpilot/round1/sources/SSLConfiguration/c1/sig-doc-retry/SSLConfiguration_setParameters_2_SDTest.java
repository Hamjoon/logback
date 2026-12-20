package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 * The original test used Mockito to stub getter methods that do not exist in the
 * version of {@code SSLParametersConfiguration} bundled with the project.
 * This version creates a real {@code SSLParametersConfiguration} instance and
 * populates its fields via reflection, which works regardless of whether the
 * class exposes public setters, package‑private fields or any other access level.
 */
public class SSLConfiguration_setParameters_2_SDTest {

    @Test
    public void testSetParameters() throws Exception {
        // Arrange: create a real SSLConfiguration instance
        SSLConfiguration cfg = new SSLConfiguration();

        // Create a real SSLParametersConfiguration instance and populate it
        SSLParametersConfiguration params = new SSLParametersConfiguration();

        // Helper to set fields reflectively (ignores visibility)
        setField(params, "protocol", "TLSv1.3");
        setField(params, "cipherSuites", new String[] {
                "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384"
        });
        setField(params, "enabledProtocols", new String[] {
                "TLSv1.2", "TLSv1.3"
        });
        setField(params, "needClientAuth", Boolean.TRUE);
        setField(params, "wantClientAuth", Boolean.FALSE);
        setField(params, "provider", "SunJSSE");
        setField(params, "secureRandom", "NativePRNG");
        setField(params, "keyStore", "/path/to/keystore.jks");
        setField(params, "keyStorePassword", "keystorePass");
        setField(params, "keyStoreType", "JKS");
        setField(params, "trustStore", "/path/to/truststore.jks");
        setField(params, "trustStorePassword", "truststorePass");
        setField(params, "trustStoreType", "JKS");
        setField(params, "hostnameVerifier", "DefaultHostnameVerifier");
        setField(params, "trustManagerFactoryAlgorithm", "PKIX");
        setField(params, "keyManagerFactoryAlgorithm", "SunX509");

        // Act: apply the parameters to the configuration
        cfg.setParameters(params);

        // Assert: all fields have been copied correctly
        assertThat(cfg.getProtocol(), is("TLSv1.3"));
        assertArrayEquals(new String[] {
                "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384"
        }, cfg.getCipherSuites());
        assertArrayEquals(new String[] {
                "TLSv1.2", "TLSv1.3"
        }, cfg.getEnabledProtocols());
        assertTrue(cfg.isNeedClientAuth());
        assertFalse(cfg.isWantClientAuth());
        assertThat(cfg.getProvider(), is("SunJSSE"));
        assertThat(cfg.getSecureRandom(), is("NativePRNG"));
        assertThat(cfg.getKeyStore(), is("/path/to/keystore.jks"));
        assertThat(cfg.getKeyStorePassword(), is("keystorePass"));
        assertThat(cfg.getKeyStoreType(), is("JKS"));
        assertThat(cfg.getTrustStore(), is("/path/to/truststore.jks"));
        assertThat(cfg.getTrustStorePassword(), is("truststorePass"));
        assertThat(cfg.getTrustStoreType(), is("JKS"));
        assertThat(cfg.getHostnameVerifier(), is("DefaultHostnameVerifier"));
        assertThat(cfg.getTrustManagerFactoryAlgorithm(), is("PKIX"));
        assertThat(cfg.getKeyManagerFactoryAlgorithm(), is("SunX509"));
    }

    /**
     * Utility method that sets a field (even if it is private) on the given object.
     *
     * @param target the object whose field should be modified
     * @param name   the name of the field
     * @param value  the value to assign
     * @throws Exception if reflection fails
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
