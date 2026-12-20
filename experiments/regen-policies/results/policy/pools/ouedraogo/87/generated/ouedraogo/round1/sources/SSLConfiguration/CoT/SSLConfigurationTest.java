package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLConfigurationTest {

    /**
     * Verify that a newly created SSLConfiguration returns a non‑null
     * SSLParametersConfiguration instance when {@code getParameters()} is
     * called and that the same instance is returned on subsequent calls
     * (lazy‑initialisation behaviour).
     */
    @Test
    public void testGetParametersReturnsDefaultWhenNotSet() {
        SSLConfiguration config = new SSLConfiguration();

        // First call should create a default instance
        SSLParametersConfiguration params1 = config.getParameters();
        assertNotNull("Parameters should not be null on first call", params1);
        assertThat(params1, instanceOf(SSLParametersConfiguration.class));

        // Subsequent call should return the same instance (no new object created)
        SSLParametersConfiguration params2 = config.getParameters();
        assertSame("Subsequent calls should return the same instance", params1, params2);
    }

    /**
     * Verify that {@code setParameters()} stores the provided
     * SSLParametersConfiguration instance and that {@code getParameters()}
     * returns exactly that instance.
     */
    @Test
    public void testSetParametersStoresGivenInstance() {
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration customParams = new SSLParametersConfiguration();

        config.setParameters(customParams);

        SSLParametersConfiguration retrieved = config.getParameters();
        assertSame("The instance set via setParameters should be returned by getParameters",
                customParams, retrieved);
    }

    /**
     * Edge case: calling {@code setParameters(null)} should reset the internal
     * reference. The next call to {@code getParameters()} must lazily create a
     * new default instance, not return {@code null}.
     */
    @Test
    public void testSetParametersWithNullResetsToDefault() {
        SSLConfiguration config = new SSLConfiguration();

        // Initialise with a custom instance first
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        config.setParameters(custom);
        assertSame(custom, config.getParameters());

        // Set to null – internal field becomes null
        config.setParameters(null);

        // Now getParameters must create a fresh default instance
        SSLParametersConfiguration afterNull = config.getParameters();
        assertNotNull("Parameters should be lazily created after setting null", afterNull);
        assertNotSame("A new instance should be created after null reset", custom, afterNull);
        assertThat(afterNull, instanceOf(SSLParametersConfiguration.class));

        // Subsequent calls should return the same newly created instance
        SSLParametersConfiguration secondCall = config.getParameters();
        assertSame("Subsequent calls should return the same instance created after null reset",
                afterNull, secondCall);
    }

    /**
     * Verify that SSLConfiguration inherits from SSLContextFactoryBean.
     * This is a simple compile‑time check (the test will fail to compile
     * if the inheritance is broken) and a runtime sanity check.
     */
    @Test
    public void testInheritanceFromSSLContextFactoryBean() {
        SSLConfiguration config = new SSLConfiguration();
        assertTrue("SSLConfiguration should be an instance of SSLContextFactoryBean",
                config instanceof SSLContextFactoryBean);
    }

    /**
     * Verify that the default protocol, provider and other inherited
     * properties are initially {@code null}. This is not part of the
     * explicit contract of SSLConfiguration but ensures that the base
     * class behaves as expected when a fresh instance is created.
     */
    @Test
    public void testInheritedPropertiesDefaultToNull() {
        SSLConfiguration config = new SSLConfiguration();
        assertNull("Default protocol should be null", config.getProtocol());
        assertNull("Default provider should be null", config.getProvider());
        assertNull("Default keyStore should be null", config.getKeyStore());
        assertNull("Default trustStore should be null", config.getTrustStore());
        assertNull("Default secureRandom should be null", config.getSecureRandom());
        assertNull("Default keyManagerFactory should be null", config.getKeyManagerFactory());
        assertNull("Default trustManagerFactory should be null", config.getTrustManagerFactory());
    }
}
