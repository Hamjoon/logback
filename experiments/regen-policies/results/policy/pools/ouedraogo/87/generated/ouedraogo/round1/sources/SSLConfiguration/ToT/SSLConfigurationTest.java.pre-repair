package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit4 test suite for {@link SSLConfiguration}.
 *
 * The tests focus on the two public methods of {@code SSLConfiguration}:
 *
 * <ul>
 *   <li>{@link SSLConfiguration#getParameters()}</li>
 *   <li>{@link SSLConfiguration#setParameters(SSLParametersConfiguration)}</li>
 * </ul>
 *
 * They cover:
 * <ul>
 *   <li>Typical usage – retrieving the default parameters object.</li>
 *   <li>Overriding the parameters object via {@code setParameters}.</li>
 *   <li>Edge case – passing {@code null} to {@code setParameters} and ensuring a new default is created.</li>
 *   <li>Singleton behaviour – repeated calls to {@code getParameters} return the same instance.</li>
 *   <li>State preservation – modifications made to the returned {@code SSLParametersConfiguration}
 *       are retained and visible on subsequent calls.</li>
 * </ul>
 *
 * No external mocking frameworks are used; real objects are constructed using the
 * public constructors and methods available in the supplied API.
 */
public class SSLConfigurationTest {

    /**
     * Helper method to create a minimal {@link ContextAware} implementation.
     * {@code ContextAwareBase} is a concrete class that implements {@code ContextAware},
     * so we can safely instantiate it directly.
     */
    private ContextAwareBase createContextAware() {
        return new ContextAwareBase() {
            // No additional behaviour required for these tests.
        };
    }

    /**
     * Verifies that {@code getParameters()} lazily creates a non‑null default
     * {@link SSLParametersConfiguration} when no parameters have been set.
     */
    @Test
    public void testGetParametersCreatesDefaultWhenNull() {
        SSLConfiguration cfg = new SSLConfiguration();

        // At this point no parameters have been set; internal field is null.
        SSLParametersConfiguration params = cfg.getParameters();

        assertNotNull("Default parameters object should not be null", params);
        assertEquals("Default parameters should be an instance of SSLParametersConfiguration",
                SSLParametersConfiguration.class, params.getClass());
    }

    /**
     * Ensures that after calling {@code setParameters} with a custom instance,
     * {@code getParameters} returns exactly that instance (no new object is created).
     */
    @Test
    public void testSetParametersOverridesDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // Create a custom parameters object and tweak a setting.
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(false);
        custom.setIncludedProtocols("TLSv1.2");

        cfg.setParameters(custom);

        SSLParametersConfiguration returned = cfg.getParameters();

        // The returned object must be the same instance we set.
        assertSame("Returned parameters should be the same instance set via setParameters", custom, returned);
        // Verify that the custom state is preserved.
        assertFalse("Hostname verification flag should be false as set", returned.getHostnameVerification());
        assertEquals("Included protocols should match the value set", "TLSv1.2", returned.getIncludedProtocols());
    }

    /**
     * Checks the behaviour when {@code null} is passed to {@code setParameters}.
     * The next call to {@code getParameters} must create a fresh default instance
     * rather than throwing a {@link NullPointerException}.
     */
    @Test
    public void testSetParametersNullResetsToDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // First obtain the default instance.
        SSLParametersConfiguration first = cfg.getParameters();
        assertNotNull(first);

        // Explicitly reset to null.
        cfg.setParameters(null);

        // Now getParameters should create a new default instance.
        SSLParametersConfiguration second = cfg.getParameters();
        assertNotNull("After setting null, getParameters must return a new non‑null instance", second);
        assertNotSame("A new default instance should be created after resetting to null", first, second);
    }

    /**
     * Validates that repeated invocations of {@code getParameters} without an
     * intervening {@code setParameters} return the exact same object (singleton per
     * {@code SSLConfiguration} instance).
     */
    @Test
    public void testParametersSingletonBehavior() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration p1 = cfg.getParameters();
        SSLParametersConfiguration p2 = cfg.getParameters();
        SSLParametersConfiguration p3 = cfg.getParameters();

        assertSame("Multiple calls to getParameters should return the same instance (p1 vs p2)", p1, p2);
        assertSame("Multiple calls to getParameters should return the same instance (p2 vs p3)", p2, p3);
    }

    /**
     * Confirms that modifications performed on the object returned by
     * {@code getParameters} are retained across subsequent calls.
     * This demonstrates that the configuration object is mutable and correctly
     * stored inside {@code SSLConfiguration}.
     */
    @Test
    public void testParametersConfigurationMutableStatePreserved() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration params = cfg.getParameters();
        params.setHostnameVerification(true);
        params.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");

        // Retrieve again and verify the changes are still present.
        SSLParametersConfiguration again = cfg.getParameters();

        assertTrue("Hostname verification flag should remain true", again.getHostnameVerification());
        assertEquals("Excluded cipher suites should retain the set value",
                "TLS_RSA_WITH_AES_128_CBC_SHA", again.getExcludedCipherSuites());
    }
}
