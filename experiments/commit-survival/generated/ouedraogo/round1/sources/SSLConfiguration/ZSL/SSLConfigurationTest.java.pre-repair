package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfigurationTest {

    /**
     * Verify that {@link SSLConfiguration#getParameters()} returns a non‑null
     * {@link SSLParametersConfiguration} instance when no parameters have been
     * set, and that the same instance is returned on subsequent calls.
     */
    @Test
    public void getParameters_ReturnsDefaultWhenNotSet() {
        SSLConfiguration config = new SSLConfiguration();

        // First call – should create a default instance
        SSLParametersConfiguration params = config.getParameters();
        assertNotNull("Default parameters object must not be null", params);

        // Second call – must return the *same* instance (cached)
        SSLParametersConfiguration secondCall = config.getParameters();
        assertSame("Subsequent calls must return the same cached instance",
                params, secondCall);
    }

    /**
     * Verify that a user supplied {@link SSLParametersConfiguration} is stored
     * and returned unchanged.
     */
    @Test
    public void setParameters_OverridesDefault() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(true);
        custom.setIncludedProtocols("TLSv1.2,TLSv1.3");
        custom.setExcludedCipherSuites("RC4,DES");

        config.setParameters(custom);

        SSLParametersConfiguration retrieved = config.getParameters();
        assertSame("The custom parameters object should be returned unchanged",
                custom, retrieved);
        assertTrue("Hostname verification flag should be true as set",
                retrieved.getHostnameVerification());
        assertEquals("Included protocols should match the value set",
                "TLSv1.2,TLSv1.3", retrieved.getIncludedProtocols());
        assertEquals("Excluded cipher suites should match the value set",
                "RC4,DES", retrieved.getExcludedCipherSuites());
    }

    /**
     * Setting {@code null} as the parameters should cause the next call to
     * {@code getParameters()} to create a fresh default instance.
     */
    @Test
    public void setParameters_NullResetsToDefault() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration first = config.getParameters();
        assertNotNull(first);

        // Explicitly reset to null
        config.setParameters(null);

        SSLParametersConfiguration afterReset = config.getParameters();
        assertNotNull("A new default instance must be created after resetting to null",
                afterReset);
        assertNotSame("The new instance must be different from the previous one",
                first, afterReset);

        // Default values are expected (e.g., hostname verification defaults to false)
        assertFalse("Hostname verification should be false in a fresh default instance",
                afterReset.getHostnameVerification());
    }

    /**
     * Modifications performed on the object returned by {@code getParameters()}
     * must be reflected on subsequent retrievals because the same instance is cached.
     */
    @Test
    public void parametersModificationPersists() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration params = config.getParameters();
        params.setExcludedCipherSuites("RC4");
        params.setNeedClientAuth(Boolean.TRUE);

        // Retrieve again and verify that the modifications are still present
        SSLParametersConfiguration again = config.getParameters();
        assertEquals("RC4", again.getExcludedCipherSuites());
        assertEquals(Boolean.TRUE, again.isNeedClientAuth());
    }

    /**
     * Ensure that after a custom parameters object is set, calling {@code setParameters(null)}
     * discards it and a new default instance is created.
     */
    @Test
    public void setParameters_CustomThenNull_ProducesNewDefault() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(true);
        config.setParameters(custom);

        // Verify custom is stored
        assertSame(custom, config.getParameters());

        // Reset to null
        config.setParameters(null);

        SSLParametersConfiguration newDefault = config.getParameters();
        assertNotSame("After resetting to null a new default instance must be created",
                custom, newDefault);
        assertFalse("Hostname verification must be false in the new default instance",
                newDefault.getHostnameVerification());
    }
}
