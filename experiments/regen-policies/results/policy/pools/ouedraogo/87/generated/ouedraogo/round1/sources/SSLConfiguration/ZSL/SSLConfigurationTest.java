package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLConfigurationTest {

    /**
     * Verify that a newly created {@link SSLConfiguration} returns a non‑null
     * {@link SSLParametersConfiguration} instance when {@code getParameters()}
     * is invoked for the first time, and that the same instance is returned on
     * subsequent calls (lazy initialisation semantics).
     */
    @Test
    public void testGetParametersCreatesDefaultWhenNull() {
        SSLConfiguration config = new SSLConfiguration();

        // First call – should create a new default parameters object
        SSLParametersConfiguration params1 = config.getParameters();
        assertNotNull("Default parameters should not be null", params1);
        assertThat(params1, instanceOf(SSLParametersConfiguration.class));

        // Second call – should return the very same instance (no re‑creation)
        SSLParametersConfiguration params2 = config.getParameters();
        assertSame("Subsequent calls must return the same instance", params1, params2);
    }

    /**
     * Verify that {@code setParameters()} correctly replaces the internally
     * stored {@link SSLParametersConfiguration} instance and that the supplied
     * configuration is returned unchanged by {@code getParameters()}.
     */
    @Test
    public void testSetParametersOverridesDefault() {
        SSLConfiguration config = new SSLConfiguration();

        // Ensure a default instance exists first
        SSLParametersConfiguration defaultParams = config.getParameters();
        assertNotNull(defaultParams);

        // Create a custom parameters object and modify a couple of properties
        SSLParametersConfiguration customParams = new SSLParametersConfiguration();
        customParams.setHostnameVerification(true);
        customParams.setIncludedProtocols("TLSv1.2,TLSv1.3");
        customParams.setNeedClientAuth(Boolean.TRUE);

        // Replace the default with the custom one
        config.setParameters(customParams);

        // Retrieval must give back exactly the object we set
        SSLParametersConfiguration retrieved = config.getParameters();
        assertSame("Retrieved parameters should be the same object set earlier", customParams, retrieved);

        // Verify that the properties we configured are preserved
        assertTrue("Hostname verification flag should be true", retrieved.getHostnameVerification());
        assertEquals("Included protocols must match", "TLSv1.2,TLSv1.3", retrieved.getIncludedProtocols());
        assertEquals("Need client auth flag must be TRUE", Boolean.TRUE, retrieved.isNeedClientAuth());
    }

    /**
     * Ensure that separate {@link SSLConfiguration} instances maintain independent
     * {@link SSLParametersConfiguration} objects. Changing the parameters of one
     * configuration must not affect the other.
     */
    @Test
    public void testParametersIsolationBetweenInstances() {
        SSLConfiguration configA = new SSLConfiguration();
        SSLConfiguration configB = new SSLConfiguration();

        // Both start with their own default parameters
        SSLParametersConfiguration paramsA = configA.getParameters();
        SSLParametersConfiguration paramsB = configB.getParameters();

        assertNotSame("Each configuration should have its own parameters instance", paramsA, paramsB);

        // Modify configA's parameters
        paramsA.setHostnameVerification(true);
        paramsA.setIncludedCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");

        // configB should remain untouched
        assertFalse("ConfigB hostname verification should remain false", configB.getParameters().getHostnameVerification());
        assertNull("ConfigB included cipher suites should be null (default)", configB.getParameters().getIncludedCipherSuites());

        // Now replace configB's parameters with a custom one
        SSLParametersConfiguration customB = new SSLParametersConfiguration();
        customB.setHostnameVerification(true);
        configB.setParameters(customB);

        // Verify isolation after replacement
        assertNotSame("After replacement, configA and configB must still hold different objects",
                configA.getParameters(), configB.getParameters());

        assertTrue("ConfigA hostname verification remains true", configA.getParameters().getHostnameVerification());
        assertTrue("ConfigB hostname verification is true from custom object", configB.getParameters().getHostnameVerification());
    }

    /**
     * Verify that calling {@code setParameters(null)} effectively resets the
     * configuration so that the next {@code getParameters()} call lazily creates
     * a fresh default instance.
     */
    @Test
    public void testSetParametersToNullResetsToDefault() {
        SSLConfiguration config = new SSLConfiguration();

        // Obtain the initial default instance
        SSLParametersConfiguration first = config.getParameters();

        // Explicitly set the internal reference to null
        config.setParameters(null);

        // The next call must create a *new* default instance, not the previous one
        SSLParametersConfiguration second = config.getParameters();
        assertNotNull(second);
        assertNotSame("A new default instance should be created after resetting to null", first, second);
    }
}
