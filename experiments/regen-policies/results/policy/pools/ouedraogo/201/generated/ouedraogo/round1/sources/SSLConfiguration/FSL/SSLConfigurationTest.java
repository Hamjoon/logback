package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLConfigurationTest {

    /**
     * Verifies that {@link SSLConfiguration#getParameters()} lazily creates a
     * non‑null {@link SSLParametersConfiguration} instance and returns the same
     * instance on subsequent calls when no explicit parameters have been set.
     */
    @Test
    public void testGetParametersLazyInitialization() {
        SSLConfiguration cfg = new SSLConfiguration();

        // first call must create a new instance
        SSLParametersConfiguration p1 = cfg.getParameters();
        assertNotNull("Parameters should be lazily created", p1);

        // second call must return the same instance (no new object)
        SSLParametersConfiguration p2 = cfg.getParameters();
        assertSame("Subsequent calls should return the same instance", p1, p2);
    }

    /**
     * Verifies that an explicitly supplied {@link SSLParametersConfiguration}
     * instance is returned by {@link SSLConfiguration#getParameters()} after
     * calling {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
     */
    @Test
    public void testSetParametersOverridesDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // create a custom parameters object and change one of its properties
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(true);

        cfg.setParameters(custom);

        SSLParametersConfiguration retrieved = cfg.getParameters();
        assertSame("Getter should return the instance that was set", custom, retrieved);
        assertTrue("Custom property must be preserved", retrieved.getHostnameVerification());
    }

    /**
     * Verifies that passing {@code null} to {@link SSLConfiguration#setParameters}
     * resets the internal state so that a subsequent call to {@code getParameters()}
     * creates a fresh instance (different from any previously set instance).
     */
    @Test
    public void testSetParametersNullResetsToDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration first = new SSLParametersConfiguration();
        cfg.setParameters(first);
        assertSame(first, cfg.getParameters());

        // Reset to null
        cfg.setParameters(null);

        SSLParametersConfiguration afterReset = cfg.getParameters();
        assertNotNull("After resetting to null, parameters must be lazily created", afterReset);
        assertNotSame("A new instance must be created after resetting to null", first, afterReset);
    }

    /**
     * Tests the inherited protocol and provider properties from {@link SSLContextFactoryBean}.
     */
    @Test
    public void testProtocolAndProviderInheritance() {
        SSLConfiguration cfg = new SSLConfiguration();

        // default values are implementation‑specific; we only verify that setters work
        cfg.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", cfg.getProtocol());

        cfg.setProvider("SunJSSE");
        assertEquals("SunJSSE", cfg.getProvider());

        // change again to ensure mutability
        cfg.setProtocol("TLSv1.3");
        assertEquals("TLSv1.3", cfg.getProtocol());

        cfg.setProvider(null);
        assertNull("Provider can be set to null", cfg.getProvider());
    }

    /**
     * Verifies that the key‑store related setters/getters behave as simple
     * reference holders.
     */
    @Test
    public void testKeyStoreSetGet() {
        SSLConfiguration cfg = new SSLConfiguration();
        KeyStoreFactoryBean ks = new KeyStoreFactoryBean();

        cfg.setKeyStore(ks);
        assertSame("KeyStore getter should return the same instance that was set", ks, cfg.getKeyStore());

        cfg.setKeyStore(null);
        assertNull("KeyStore getter should return null after resetting", cfg.getKeyStore());
    }

    /**
     * Verifies that the trust‑store related setters/getters behave as simple
     * reference holders.
     */
    @Test
    public void testTrustStoreSetGet() {
        SSLConfiguration cfg = new SSLConfiguration();
        TrustManagerFactoryFactoryBean tmf = new TrustManagerFactoryFactoryBean();

        cfg.setTrustStore(tmf);
        assertSame("TrustStore getter should return the same instance that was set", tmf, cfg.getTrustStore());

        cfg.setTrustStore(null);
        assertNull("TrustStore getter should return null after resetting", cfg.getTrustStore());
    }

    /**
     * Verifies that the secure‑random related setters/getters behave as simple
     * reference holders.
     */
    @Test
    public void testSecureRandomSetGet() {
        SSLConfiguration cfg = new SSLConfiguration();
        SecureRandomFactoryBean sr = new SecureRandomFactoryBean();

        cfg.setSecureRandom(sr);
        assertSame("SecureRandom getter should return the same instance that was set", sr, cfg.getSecureRandom());

        cfg.setSecureRandom(null);
        assertNull("SecureRandom getter should return null after resetting", cfg.getSecureRandom());
    }

    /**
     * Verifies that the key‑manager‑factory related setters/getters behave as simple
     * reference holders.
     */
    @Test
    public void testKeyManagerFactorySetGet() {
        SSLConfiguration cfg = new SSLConfiguration();
        KeyManagerFactoryFactoryBean kmf = new KeyManagerFactoryFactoryBean();

        cfg.setKeyManagerFactory(kmf);
        assertSame("KeyManagerFactory getter should return the same instance that was set", kmf, cfg.getKeyManagerFactory());

        cfg.setKeyManagerFactory(null);
        assertNull("KeyManagerFactory getter should return null after resetting", cfg.getKeyManagerFactory());
    }

    /**
     * Verifies that the trust‑manager‑factory related setters/getters behave as simple
     * reference holders.
     */
    @Test
    public void testTrustManagerFactorySetGet() {
        SSLConfiguration cfg = new SSLConfiguration();
        TrustManagerFactoryFactoryBean tmf = new TrustManagerFactoryFactoryBean();

        cfg.setTrustManagerFactory(tmf);
        assertSame("TrustManagerFactory getter should return the same instance that was set", tmf, cfg.getTrustManagerFactory());

        cfg.setTrustManagerFactory(null);
        assertNull("TrustManagerFactory getter should return null after resetting", cfg.getTrustManagerFactory());
    }

    /**
     * Ensures that the {@link SSLConfiguration} can be instantiated without throwing
     * any unexpected exceptions and that its class hierarchy is as expected.
     */
    @Test
    public void testClassStructure() {
        SSLConfiguration cfg = new SSLConfiguration();
        assertThat(cfg, instanceOf(SSLContextFactoryBean.class));
        assertThat(cfg, instanceOf(SSLConfiguration.class));
    }
}
