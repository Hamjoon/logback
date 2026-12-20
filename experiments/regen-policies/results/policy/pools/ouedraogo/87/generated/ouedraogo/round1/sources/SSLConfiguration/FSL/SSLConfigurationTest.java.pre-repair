package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfigurationTest {

    /**
     * Verify that {@link SSLConfiguration#getParameters()} lazily creates a
     * non‑null {@link SSLParametersConfiguration} when no parameters have been
     * set and that the same instance is returned on subsequent calls.
     */
    @Test
    public void testGetParametersCreatesDefaultWhenNull() {
        SSLConfiguration config = new SSLConfiguration();

        // Initially the internal field is null, so a default instance should be created.
        SSLParametersConfiguration params1 = config.getParameters();
        assertNotNull("Default parameters should not be null", params1);

        // Subsequent calls must return the *same* instance (lazy init, not a new one each time).
        SSLParametersConfiguration params2 = config.getParameters();
        assertSame("Subsequent calls should return the same parameters instance", params1, params2);
    }

    /**
     * Verify that {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}
     * stores the supplied instance and that {@link #getParameters()} returns it.
     */
    @Test
    public void testSetParametersAssignsProvidedInstance() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(true);
        custom.setIncludedProtocols("TLSv1.2");

        config.setParameters(custom);

        SSLParametersConfiguration retrieved = config.getParameters();
        assertSame("Retrieved parameters should be the same instance that was set", custom, retrieved);
        assertTrue("Hostname verification flag should be preserved", retrieved.getHostnameVerification());
        assertEquals("Included protocols should be preserved", "TLSv1.2", retrieved.getIncludedProtocols());
    }

    /**
     * Verify that setting {@code null} resets the configuration so that a new
     * default {@link SSLParametersConfiguration} is created on the next call to
     * {@link #getParameters()}.
     */
    @Test
    public void testSetParametersNullResetsToDefault() {
        SSLConfiguration config = new SSLConfiguration();

        // Prime the lazy field with a default instance.
        SSLParametersConfiguration first = config.getParameters();

        // Reset by setting null.
        config.setParameters(null);

        // A new default instance should be created now.
        SSLParametersConfiguration second = config.getParameters();
        assertNotNull("Parameters after resetting to null should not be null", second);
        assertNotSame("A new instance should be created after resetting to null", first, second);
    }

    /**
     * Verify that modifications performed on the object returned by
     * {@link #getParameters()} affect the same instance stored inside the
     * {@link SSLConfiguration}.
     */
    @Test
    public void testParameterModificationPersists() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration params = config.getParameters();
        params.setNeedClientAuth(Boolean.TRUE);
        params.setWantClientAuth(Boolean.FALSE);
        params.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");

        // Retrieve again and ensure the changes are visible.
        SSLParametersConfiguration retrieved = config.getParameters();
        assertSame("Retrieved instance should be the same as the modified one", params, retrieved);
        assertEquals("Need client auth should be true", Boolean.TRUE, retrieved.isNeedClientAuth());
        assertEquals("Want client auth should be false", Boolean.FALSE, retrieved.isWantClientAuth());
        assertEquals("Excluded cipher suites should match", "TLS_RSA_WITH_AES_128_CBC_SHA", retrieved.getExcludedCipherSuites());
    }

    /**
     * Verify that the default {@link SSLParametersConfiguration} returned by
     * {@link #getParameters()} is a fresh object (its fields start with default
     * values) and that calling the setter afterwards replaces it.
     */
    @Test
    public void testDefaultParametersHaveDefaultValuesAndCanBeReplaced() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration defaultParams = config.getParameters();

        // By contract of SSLParametersConfiguration (inherits from ContextAwareBase),
        // boolean flags default to false and string fields default to null.
        assertFalse("Hostname verification default should be false", defaultParams.getHostnameVerification());
        assertNull("Included protocols default should be null", defaultParams.getIncludedProtocols());
        assertNull("Excluded protocols default should be null", defaultParams.getExcludedProtocols());
        assertNull("Included cipher suites default should be null", defaultParams.getIncludedCipherSuites());
        assertNull("Excluded cipher suites default should be null", defaultParams.getExcludedCipherSuites());
        assertNull("Need client auth default should be null", defaultParams.isNeedClientAuth());
        assertNull("Want client auth default should be null", defaultParams.isWantClientAuth());

        // Replace with a custom instance.
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(true);
        config.setParameters(custom);

        SSLParametersConfiguration afterReplace = config.getParameters();
        assertSame("After replacement, getParameters should return the custom instance", custom, afterReplace);
        assertTrue("Custom hostname verification flag should be true", afterReplace.getHostnameVerification());
    }
}
