/**
 * JUnit 4 test suite for {@link ch.qos.logback.core.net.ssl.SSLConfiguration}.
 *
 * The tests cover:
 *   1. Public API extraction.
 *   2. Basic functionality of each public method.
 *   3. Edge‑case handling (null parameters, lazy initialization, object identity).
 *
 * No external mocking frameworks are used – the tests instantiate real objects
 * from the supplied API only.
 */
package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfigurationTest {

    /**
     * Public methods of {@link SSLConfiguration} (extracted manually):
     *
     *   - {@code SSLParametersConfiguration getParameters()}
     *   - {@code void setParameters(SSLParametersConfiguration parameters)}
     *
     * The class inherits many other methods from {@link SSLContextFactoryBean},
     * but this test suite focuses solely on the two methods declared in
     * {@code SSLConfiguration}.
     */

    /**
     * Verify that {@code getParameters()} lazily creates a default
     * {@link SSLParametersConfiguration} when none has been set.
     */
    @Test
    public void getParametersCreatesDefaultWhenNull() {
        SSLConfiguration cfg = new SSLConfiguration();

        // At this point no parameters have been set – the field is null.
        SSLParametersConfiguration params = cfg.getParameters();

        assertNotNull("getParameters() should never return null", params);
        assertTrue("Returned object must be an instance of SSLParametersConfiguration",
                params instanceof SSLParametersConfiguration);
    }

    /**
     * Verify that repeated calls to {@code getParameters()} return the same
     * instance (i.e., the lazy‑initialised object is cached).
     */
    @Test
    public void getParametersReturnsSameInstanceOnRepeatedCalls() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration firstCall = cfg.getParameters();
        SSLParametersConfiguration secondCall = cfg.getParameters();

        assertSame("Subsequent calls must return the identical instance",
                firstCall, secondCall);
    }

    /**
     * Verify that {@code setParameters(...)} stores the supplied instance
     * and that {@code getParameters()} subsequently returns that exact instance.
     */
    @Test
    public void setParametersAssignsProvidedInstance() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        // Change a property to make the object recognisable
        custom.setHostnameVerification(true);

        cfg.setParameters(custom);

        SSLParametersConfiguration retrieved = cfg.getParameters();

        assertSame("getParameters() must return the instance supplied via setParameters()",
                custom, retrieved);
        assertTrue("The property set on the custom instance must be preserved",
                retrieved.getHostnameVerification());
    }

    /**
     * Verify that passing {@code null} to {@code setParameters(...)} clears the
     * internal reference, causing the next {@code getParameters()} call to
     * create a fresh default instance.
     */
    @Test
    public void setParametersNullResetsToDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // First obtain the default instance (lazy init)
        SSLParametersConfiguration default1 = cfg.getParameters();

        // Explicitly clear the configuration
        cfg.setParameters(null);

        // Now a new default should be created
        SSLParametersConfiguration default2 = cfg.getParameters();

        assertNotNull("After setting null, getParameters() must still return a non‑null object", default2);
        assertNotSame("A new default instance must be created after clearing the previous one",
                default1, default2);
    }

    /**
     * Verify that a custom {@link SSLParametersConfiguration} can be modified
     * after being set, and those modifications are visible through
     * {@code getParameters()} (demonstrating that the stored reference is mutable).
     */
    @Test
    public void parametersObjectIsMutableAfterBeingSet() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        cfg.setParameters(custom);

        // Mutate the stored object
        custom.setIncludedProtocols("TLSv1.2,TLSv1.3");

        SSLParametersConfiguration retrieved = cfg.getParameters();
        assertEquals("Mutations on the stored parameters object must be reflected",
                "TLSv1.2,TLSv1.3", retrieved.getIncludedProtocols());
    }

    /**
     * Verify that calling {@code setParameters(...)} with the same instance
     * does not change object identity – the reference remains unchanged.
     */
    @Test
    public void setParametersWithSameInstanceHasNoSideEffect() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        cfg.setParameters(custom);
        SSLParametersConfiguration first = cfg.getParameters();

        // Set the same instance again
        cfg.setParameters(custom);
        SSLParametersConfiguration second = cfg.getParameters();

        assertSame("Re‑setting the same instance should keep the identical reference",
                first, second);
    }
}
