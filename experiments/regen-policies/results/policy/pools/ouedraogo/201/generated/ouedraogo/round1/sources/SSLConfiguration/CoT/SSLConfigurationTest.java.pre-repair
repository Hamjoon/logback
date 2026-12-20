package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLConfigurationTest {

    /**
     * Lists the public methods of SSLConfiguration.
     *
     * <pre>
     * public SSLParametersConfiguration getParameters()
     * public void setParameters(SSLParametersConfiguration parameters)
     * </pre>
     */

    /**
     * Verify that {@code getParameters()} creates a non‑null default
     * {@link SSLParametersConfiguration} when no parameters have been set.
     */
    @Test
    public void testGetParametersCreatesDefaultWhenNull() {
        SSLConfiguration cfg = new SSLConfiguration();

        // At this point, the internal 'parameters' field is null.
        SSLParametersConfiguration params = cfg.getParameters();

        assertNotNull("Default parameters instance should not be null", params);
        assertTrue("Returned object should be an instance of SSLParametersConfiguration",
                params instanceof SSLParametersConfiguration);
    }

    /**
     * Verify that {@code setParameters(...)} stores the supplied instance and that
     * {@code getParameters()} returns the same instance.
     */
    @Test
    public void testSetParametersStoresProvidedInstance() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        cfg.setParameters(custom);

        SSLParametersConfiguration retrieved = cfg.getParameters();

        assertSame("The instance set via setParameters should be returned by getParameters",
                custom, retrieved);
    }

    /**
     * Verify that calling {@code setParameters(null)} resets the internal state.
     * Subsequent {@code getParameters()} should return a new default instance,
     * not the previous one.
     */
    @Test
    public void testSetParametersNullResetsAndCreatesNewDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // First obtain a default instance.
        SSLParametersConfiguration first = cfg.getParameters();
        assertNotNull(first);

        // Reset by passing null.
        cfg.setParameters(null);

        // Now getParameters should create a new instance.
        SSLParametersConfiguration second = cfg.getParameters();
        assertNotNull(second);
        assertNotSame("A new default instance should be created after setting null",
                first, second);
    }

    /**
     * Verify that repeated calls to {@code getParameters()} without an intervening
     * {@code setParameters(...)} return the same cached instance.
     */
    @Test
    public void testGetParametersReturnsSameInstanceOnRepeatedCalls() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration firstCall = cfg.getParameters();
        SSLParametersConfiguration secondCall = cfg.getParameters();

        assertSame("Multiple calls to getParameters should return the same instance",
                firstCall, secondCall);
    }

    /**
     * Edge‑case: after setting a custom parameters object, calling {@code setParameters(null)}
     * should discard the custom object and subsequent {@code getParameters()} should return a
     * fresh default instance (different from the custom one).
     */
    @Test
    public void testReplaceCustomParametersWithNull() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        cfg.setParameters(custom);
        assertSame(custom, cfg.getParameters());

        // Now reset with null.
        cfg.setParameters(null);
        SSLParametersConfiguration afterReset = cfg.getParameters();

        assertNotNull(afterReset);
        assertNotSame("After resetting with null, getParameters should not return the previous custom instance",
                custom, afterReset);
    }
}
