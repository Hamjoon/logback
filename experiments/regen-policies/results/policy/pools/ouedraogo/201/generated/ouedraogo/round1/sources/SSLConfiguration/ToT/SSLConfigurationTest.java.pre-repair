package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLConfiguration}.
 *
 * <p>Only the public API of {@code SSLConfiguration} and the
 * classes listed in the problem statement are used. No mocking or
 * subclassing of library abstractions is performed.</p>
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>Lazy creation of a default {@link SSLParametersConfiguration}
 *       when {@code getParameters()} is invoked before any explicit
 *       configuration.</li>
 *   <li>Correct handling of {@code setParameters(...)} with a non‑null
 *       instance.</li>
 *   <li>Behaviour when {@code setParameters(null)} is called – the next
 *       call to {@code getParameters()} must create a fresh default
 *       instance.</li>
 *   <li>Idempotence – repeated calls to {@code getParameters()} must
 *       return the very same object (no accidental recreation).</li>
 * </ul>
 */
public class SSLConfigurationTest {

    /**
     * Verify that a newly created {@link SSLConfiguration} lazily creates
     * a default {@link SSLParametersConfiguration} when {@code getParameters()}
     * is called for the first time.
     */
    @Test
    public void getParameters_createsDefaultWhenNoneSet() {
        SSLConfiguration config = new SSLConfiguration();

        // No parameters have been set yet – the field should be null.
        // (We cannot access the private field directly, so we rely on the
        // observable contract: the returned object must be non‑null.)
        SSLParametersConfiguration params = config.getParameters();

        assertNotNull("Default parameters instance should be created", params);
        // The returned instance must be of the expected concrete type.
        assertTrue("Instance should be SSLParametersConfiguration",
                params instanceof SSLParametersConfiguration);
    }

    /**
     * Ensure that subsequent calls to {@code getParameters()} return the
     * same instance that was created lazily the first time.
     */
    @Test
    public void getParameters_multipleCalls_returnSameInstance() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration first = config.getParameters();
        SSLParametersConfiguration second = config.getParameters();

        assertSame("Multiple calls must return the same instance",
                first, second);
    }

    /**
     * When a user supplies an explicit {@link SSLParametersConfiguration}
     * via {@code setParameters(...)} the same instance must be returned by
     * {@code getParameters()} and no default object should be created.
     */
    @Test
    public void setParameters_nonNull_overwritesDefault() {
        SSLConfiguration config = new SSLConfiguration();

        // Prepare a custom parameters object and set a distinctive property.
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(false); // any mutating call is fine

        config.setParameters(custom);

        SSLParametersConfiguration retrieved = config.getParameters();

        assertSame("The instance set via setParameters must be returned",
                custom, retrieved);
        // Verify that the property we set earlier is still present.
        assertFalse("Hostname verification flag must reflect the value set on the custom instance",
                retrieved.getHostnameVerification());
    }

    /**
     * After an explicit non‑null configuration has been set, calling
     * {@code getParameters()} must not replace it with a new default.
     */
    @Test
    public void setParameters_thenGetParameters_doesNotCreateNewDefault() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(true);
        config.setParameters(custom);

        // First retrieval – should be the custom instance.
        SSLParametersConfiguration first = config.getParameters();

        // Second retrieval – still the same custom instance.
        SSLParametersConfiguration second = config.getParameters();

        assertSame("Custom parameters must survive subsequent get calls", first, second);
        assertTrue("Hostname verification flag must be true as set on the custom instance",
                second.getHostnameVerification());
    }

    /**
     * Passing {@code null} to {@code setParameters} should clear the current
     * configuration. The next call to {@code getParameters()} must then create
     * a fresh default instance (different from any previous instance).
     */
    @Test
    public void setParameters_null_resetsToDefaultOnNextGet() {
        SSLConfiguration config = new SSLConfiguration();

        // First, obtain the default instance.
        SSLParametersConfiguration default1 = config.getParameters();

        // Explicitly clear it.
        config.setParameters(null);

        // Now request parameters again – a new default should be created.
        SSLParametersConfiguration default2 = config.getParameters();

        assertNotNull("A new default instance must be created after resetting to null", default2);
        assertNotSame("The new default must be a different object than the previous one",
                default1, default2);
    }

    /**
     * Verify that a custom {@link SSLParametersConfiguration} can be set,
     * cleared (by passing {@code null}), and then re‑set to another custom
     * instance without any cross‑contamination.
     */
    @Test
    public void setParameters_sequence_ofDifferentInstances_behavesCorrectly() {
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration firstCustom = new SSLParametersConfiguration();
        firstCustom.setHostnameVerification(false);
        config.setParameters(firstCustom);
        assertSame(firstCustom, config.getParameters());

        // Clear the configuration.
        config.setParameters(null);
        SSLParametersConfiguration afterClear = config.getParameters();
        assertNotNull(afterClear);
        assertNotSame(firstCustom, afterClear);

        // Set a second custom instance.
        SSLParametersConfiguration secondCustom = new SSLParametersConfiguration();
        secondCustom.setHostnameVerification(true);
        config.setParameters(secondCustom);
        assertSame(secondCustom, config.getParameters());
    }
}
