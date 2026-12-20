package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLConfigurationTest {

    /**
     * Verify that a newly created SSLConfiguration returns a non‑null default
     * SSLParametersConfiguration instance from {@code getParameters()}.
     */
    @Test
    public void testGetParametersReturnsDefaultWhenNoneSet() {
        SSLConfiguration cfg = new SSLConfiguration();
        SSLParametersConfiguration params = cfg.getParameters();

        assertNotNull("Default parameters should never be null", params);
        // The default instance should be of the expected type
        assertThat(params, instanceOf(SSLParametersConfiguration.class));
    }

    /**
     * Verify that successive calls to {@code getParameters()} return the same
     * instance (lazy‑initialisation semantics).
     */
    @Test
    public void testGetParametersReturnsSameInstanceOnRepeatedCalls() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration firstCall = cfg.getParameters();
        SSLParametersConfiguration secondCall = cfg.getParameters();

        assertSame("Repeated getParameters() calls should return the same object",
                firstCall, secondCall);
    }

    /**
     * Verify that {@code setParameters()} stores the supplied configuration
     * and that {@code getParameters()} returns exactly that instance.
     */
    @Test
    public void testSetParametersStoresProvidedInstance() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        // change a property to make the instance identifiable
        custom.setHostnameVerification(true);

        cfg.setParameters(custom);
        SSLParametersConfiguration retrieved = cfg.getParameters();

        // The retrieved instance must be the same object we set
        assertSame("setParameters should make getParameters return the same instance",
                custom, retrieved);
        // The state we changed must be preserved
        assertTrue("Hostname verification flag must be preserved after set/get",
                retrieved.getHostnameVerification());
    }

    /**
     * Edge case: calling {@code setParameters(null)} should clear the internal
     * reference. A subsequent {@code getParameters()} call must then lazily
     * create a fresh default configuration (i.e., not return null).
     */
    @Test
    public void testSetParametersWithNullResetsToDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        // First set a custom configuration to ensure the field is non‑null
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setHostnameVerification(true);
        cfg.setParameters(custom);
        assertSame(custom, cfg.getParameters());

        // Now reset with null
        cfg.setParameters(null);

        SSLParametersConfiguration afterReset = cfg.getParameters();

        assertNotNull("After setting null, getParameters should create a default instance",
                afterReset);
        // The newly created default instance must not be the same as the previous custom one
        assertNotSame("The default instance after reset must be a new object",
                custom, afterReset);
        // The default instance should have the default state (hostname verification false by default)
        assertFalse("Default hostname verification should be false",
                afterReset.getHostnameVerification());
    }

    /**
     * Verify that a custom configuration's other mutable properties survive the
     * set/get round‑trip. This tests that the object reference is stored
     * unchanged rather than being copied or altered.
     */
    @Test
    public void testCustomParametersStatePreserved() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        custom.setIncludedProtocols("TLSv1.2,TLSv1.3");
        custom.setExcludedCipherSuites("RC4,DES");
        custom.setNeedClientAuth(Boolean.TRUE);
        custom.setWantClientAuth(Boolean.FALSE);

        cfg.setParameters(custom);
        SSLParametersConfiguration retrieved = cfg.getParameters();

        assertEquals("Included protocols must be preserved",
                "TLSv1.2,TLSv1.3", retrieved.getIncludedProtocols());
        assertEquals("Excluded cipher suites must be preserved",
                "RC4,DES", retrieved.getExcludedCipherSuites());
        assertEquals("Need client auth flag must be preserved",
                Boolean.TRUE, retrieved.isNeedClientAuth());
        assertEquals("Want client auth flag must be preserved",
                Boolean.FALSE, retrieved.isWantClientAuth());
    }
}
