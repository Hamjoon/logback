package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLConfigurationTest {

    /**
     * Verify that {@link SSLConfiguration#getParameters()} creates a default
     * {@link SSLParametersConfiguration} instance when none has been set.
     */
    @Test
    public void testGetParametersCreatesDefaultWhenNull() {
        SSLConfiguration cfg = new SSLConfiguration();

        // pre‑condition: the internal field is null (cannot access directly,
        // but we rely on the contract of the method)
        SSLParametersConfiguration params = cfg.getParameters();

        assertNotNull("getParameters() should never return null", params);
        assertThat(params, instanceOf(SSLParametersConfiguration.class));
    }

    /**
     * Verify that successive calls to {@code getParameters()} return the same
     * instance (i.e. the default is cached).
     */
    @Test
    public void testGetParametersReturnsSameInstance() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration first = cfg.getParameters();
        SSLParametersConfiguration second = cfg.getParameters();

        assertSame("Subsequent calls should return the same instance", first, second);
    }

    /**
     * Verify that {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}
     * stores the supplied object and that {@code getParameters()} returns it.
     */
    @Test
    public void testSetParametersAssignsProvidedInstance() {
        SSLConfiguration cfg = new SSLConfiguration();
        SSLParametersConfiguration custom = new SSLParametersConfiguration();

        cfg.setParameters(custom);
        SSLParametersConfiguration returned = cfg.getParameters();

        assertSame("getParameters() should return the instance supplied via setParameters()", custom, returned);
    }

    /**
     * Edge case: setting the parameters to {@code null} should reset the
     * internal reference. A subsequent call to {@code getParameters()} must
     * create a fresh default instance.
     */
    @Test
    public void testSetParametersNullResetsToDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // first obtain the default instance
        SSLParametersConfiguration default1 = cfg.getParameters();

        // explicitly set null
        cfg.setParameters(null);

        // now getParameters should create a *new* default instance
        SSLParametersConfiguration default2 = cfg.getParameters();

        assertNotNull("After setting null, getParameters() must still return a non‑null object", default2);
        assertNotSame("A new default instance should be created after resetting to null", default1, default2);
    }

    /**
     * Edge case: replace an existing custom configuration with another one
     * and verify that the replacement is effective.
     */
    @Test
    public void testReplaceParametersWithAnotherInstance() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration first = new SSLParametersConfiguration();
        SSLParametersConfiguration second = new SSLParametersConfiguration();

        cfg.setParameters(first);
        assertSame(first, cfg.getParameters());

        cfg.setParameters(second);
        assertSame(second, cfg.getParameters());
        assertNotSame(first, cfg.getParameters());
    }

    /**
     * Verify that a freshly created {@link SSLConfiguration} does not expose
     * any of the inherited {@code SSLContextFactoryBean} configuration
     * properties (they should be {@code null} or default). This is not a direct
     * requirement of the class under test but ensures that the base class does
     * not interfere with the simple getter/setter behaviour.
     */
    @Test
    public void testInheritedPropertiesAreInitiallyNull() {
        SSLConfiguration cfg = new SSLConfiguration();

        // The base class uses simple getters/setters; we check a few representative ones.
        assertNull("Protocol should be null by default", cfg.getProtocol());
        assertNull("Provider should be null by default", cfg.getProvider());
        assertNull("KeyStore should be null by default", cfg.getKeyStore());
        assertNull("TrustStore should be null by default", cfg.getTrustStore());
        assertNull("SecureRandom should be null by default", cfg.getSecureRandom());
        assertNull("KeyManagerFactory should be null by default", cfg.getKeyManagerFactory());
        assertNull("TrustManagerFactory should be null by default", cfg.getTrustManagerFactory());
    }

    /**
     * Verify that calling {@code createContext(null)} on a brand‑new
     * {@link SSLConfiguration} throws the expected checked exceptions.
     * The method belongs to the superclass; we include it to demonstrate that
     * the class can be instantiated without requiring a real {@link ContextAware}
     * implementation.
     */
    @Test(expected = java.security.NoSuchAlgorithmException.class)
    public void testCreateContextWithMissingAlgorithm() throws Exception {
        SSLConfiguration cfg = new SSLConfiguration();
        // No protocol is set, so the default call should fail with NoSuchAlgorithmException.
        cfg.createContext(null);
    }
}
