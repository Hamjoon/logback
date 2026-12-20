package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLConfiguration}.
 *
 * <p>Each public method of {@code SSLConfiguration} is exercised with
 * typical, edge‑case and error‑scenario tests.  No mocking frameworks are used;
 * all objects are created via their public constructors as required by the
 * problem statement.</p>
 */
public class SSLConfigurationTest {

    /**
     * Verify that {@code getParameters()} lazily creates a default
     * {@link SSLParametersConfiguration} when none has been set and that the
     * same instance is returned on subsequent calls (i.e. the field is cached).
     */
    @Test
    public void getParameters_createsAndCachesDefaultInstance() {
        SSLConfiguration cfg = new SSLConfiguration();

        // At this point no parameters have been set → expect a new instance
        SSLParametersConfiguration p1 = cfg.getParameters();
        assertNotNull("First call to getParameters() should not return null", p1);
        assertThat(p1, instanceOf(SSLParametersConfiguration.class));

        // Subsequent call must return the very same object (cached)
        SSLParametersConfiguration p2 = cfg.getParameters();
        assertSame("Subsequent call should return the cached instance", p1, p2);
    }

    /**
     * Verify that {@code setParameters()} correctly replaces the internal
     * {@link SSLParametersConfiguration} with the supplied instance.
     */
    @Test
    public void setParameters_replacesExistingInstance() {
        SSLConfiguration cfg = new SSLConfiguration();

        // Create a custom parameters object and configure a distinct property
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(false); // any non‑default value

        cfg.setParameters(custom);

        // getParameters() must now return the exact object we set
        SSLParametersConfiguration retrieved = cfg.getParameters();
        assertSame("setParameters should replace the stored instance", custom, retrieved);
        assertFalse("The custom property should be preserved", retrieved.getHostnameVerification());
    }

    /**
     * Edge case: setting the parameters field to {@code null}.
     *
     * <p>According to the implementation, a subsequent call to
     * {@code getParameters()} must recreate a fresh default instance.</p>
     */
    @Test
    public void setParameters_null_resetsToDefaultOnNextGet() {
        SSLConfiguration cfg = new SSLConfiguration();

        // First obtain the default instance
        SSLParametersConfiguration default1 = cfg.getParameters();

        // Explicitly set the field to null
        cfg.setParameters(null);

        // Now getParameters() should create a new default instance,
        // different from the one obtained before the null assignment.
        SSLParametersConfiguration default2 = cfg.getParameters();
        assertNotNull("After setting null, getParameters must still return a non‑null object", default2);
        assertNotSame("A new default instance should be created after null assignment", default1, default2);
    }

    /**
     * Additional sanity check: the default {@link SSLParametersConfiguration}
     * returned by {@code getParameters()} should have its own independent state.
     *
     * <p>This test confirms that mutating the returned object does not affect a
     * newly created default instance after a manual reset.</p>
     */
    @Test
    public void defaultParameters_areIndependentlyMutable() {
        SSLConfiguration cfg = new SSLConfiguration();

        // Obtain default and mutate a property
        SSLParametersConfiguration p = cfg.getParameters();
        p.setHostnameVerification(false);
        assertFalse(p.getHostnameVerification());

        // Reset to null to force recreation
        cfg.setParameters(null);
        SSLParametersConfiguration recreated = cfg.getParameters();

        // The newly created default must have the original (true) value
        assertTrue("Recreated default must not retain mutation of previous instance",
                recreated.getHostnameVerification());
    }
}
