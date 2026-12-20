package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfigurationTest {

    /**
     * Verify that {@link SSLConfiguration#getParameters()} lazily creates a
     * non‑null {@link SSLParametersConfiguration} when none has been set and
     * that the same instance is returned on subsequent calls.
     */
    @Test
    public void testGetParametersCreatesDefaultAndCachesIt() {
        SSLConfiguration cfg = new SSLConfiguration();

        // First call must create a default instance
        SSLParametersConfiguration params1 = cfg.getParameters();
        assertNotNull("Default parameters object should not be null", params1);

        // Second call must return the *same* object (caching behaviour)
        SSLParametersConfiguration params2 = cfg.getParameters();
        assertSame("Subsequent getParameters() calls should return the same instance",
                params1, params2);
    }

    /**
     * Verify that after explicitly setting a parameters object via
     * {@link SSLConfiguration#setParameters(SSLParametersConfiguration)} the
     * object returned by {@link SSLConfiguration#getParameters()} is exactly the
     * one that was supplied.
     */
    @Test
    public void testSetParametersOverridesDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // Create a custom parameters instance and change a property
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(true);
        custom.setIncludedProtocols("TLSv1.2,TLSv1.3");
        custom.setNeedClientAuth(Boolean.TRUE);

        // Inject it
        cfg.setParameters(custom);

        // Retrieval must give back the same instance with the same state
        SSLParametersConfiguration retrieved = cfg.getParameters();
        assertSame("setParameters should make getParameters return the same instance",
                custom, retrieved);
        assertTrue("Hostname verification flag must be preserved", retrieved.getHostnameVerification());
        assertEquals("Included protocols must be preserved",
                "TLSv1.2,TLSv1.3", retrieved.getIncludedProtocols());
        assertEquals("Need client auth must be preserved",
                Boolean.TRUE, retrieved.isNeedClientAuth());
    }

    /**
     * Ensure that passing {@code null} to {@link SSLConfiguration#setParameters}
     * resets the internal reference so that a subsequent call to
     * {@link SSLConfiguration#getParameters()} produces a fresh default instance.
     */
    @Test
    public void testSetParametersWithNullResetsToDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // Prime the cache with a default instance
        SSLParametersConfiguration first = cfg.getParameters();
        assertNotNull(first);

        // Reset with null
        cfg.setParameters(null);

        // Now a new call must create a *different* default instance
        SSLParametersConfiguration second = cfg.getParameters();
        assertNotNull(second);
        assertNotSame("After setting null, getParameters should produce a new instance",
                first, second);
    }

    /**
     * Confirm that each {@link SSLConfiguration} instance maintains its own
     * independent {@link SSLParametersConfiguration} object.
     */
    @Test
    public void testMultipleConfigurationsAreIndependent() {
        SSLConfiguration cfgA = new SSLConfiguration();
        SSLConfiguration cfgB = new SSLConfiguration();

        SSLParametersConfiguration paramsA = cfgA.getParameters();
        SSLParametersConfiguration paramsB = cfgB.getParameters();

        assertNotSame("Different SSLConfiguration objects must not share the same parameters instance",
                paramsA, paramsB);

        // Mutate one and verify the other is unaffected
        paramsA.setHostnameVerification(true);
        assertTrue("Modification on cfgA parameters should not affect cfgB",
                paramsA.getHostnameVerification());
        assertFalse("cfgB parameters should retain default value",
                paramsB.getHostnameVerification());
    }
}
