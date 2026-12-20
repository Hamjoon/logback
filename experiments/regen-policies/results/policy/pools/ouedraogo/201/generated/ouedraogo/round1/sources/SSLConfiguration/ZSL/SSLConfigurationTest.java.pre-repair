package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLConfigurationTest {

    /**
     * Verify that a newly created {@link SSLConfiguration} lazily creates a
     * default {@link SSLParametersConfiguration} instance when {@code getParameters()}
     * is invoked and that the same instance is returned on subsequent calls.
     */
    @Test
    public void testGetParametersCreatesDefaultWhenNoneSet() {
        SSLConfiguration cfg = new SSLConfiguration();

        // No parameters have been set yet – getParameters should create a default one
        SSLParametersConfiguration params1 = cfg.getParameters();
        assertNotNull("Default parameters object should not be null", params1);
        assertTrue("Default object should be an instance of SSLParametersConfiguration",
                params1 instanceof SSLParametersConfiguration);

        // Subsequent call must return the *same* instance (caching behaviour)
        SSLParametersConfiguration params2 = cfg.getParameters();
        assertSame("Subsequent getParameters() calls should return the same instance",
                params1, params2);
    }

    /**
     * Verify that {@code setParameters()} stores the supplied instance and that
     * {@code getParameters()} returns exactly that instance.
     */
    @Test
    public void testSetParametersStoresProvidedInstance() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration customParams = new SSLParametersConfiguration();
        // Change a known property so we can later verify it is retained
        customParams.setHostnameVerification(true);
        customParams.setIncludedProtocols("TLSv1.2,TLSv1.3");

        cfg.setParameters(customParams);

        SSLParametersConfiguration retrieved = cfg.getParameters();
        assertSame("getParameters() should return the instance supplied via setParameters()",
                customParams, retrieved);
        assertTrue("Hostname verification flag should be preserved", retrieved.getHostnameVerification());
        assertEquals("Included protocols should be preserved",
                "TLSv1.2,TLSv1.3", retrieved.getIncludedProtocols());
    }

    /**
     * Verify that setting the parameters to {@code null} resets the internal
     * reference so that the next call to {@code getParameters()} creates a new
     * default instance.
     */
    @Test
    public void testSetParametersToNullResetsToDefault() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration first = cfg.getParameters();
        cfg.setParameters(null); // explicitly reset

        SSLParametersConfiguration second = cfg.getParameters();
        assertNotSame("After setting null, getParameters() should create a new instance",
                first, second);
        // The new instance should have default values – hostname verification defaults to false
        assertFalse("Default hostname verification should be false",
                second.getHostnameVerification());
    }

    /**
     * Verify that modifications made to the object returned by {@code getParameters()}
     * are reflected in subsequent calls (i.e., the same mutable instance is used).
     */
    @Test
    public void testParametersModificationIsReflected() {
        SSLConfiguration cfg = new SSLConfiguration();

        SSLParametersConfiguration params = cfg.getParameters();
        params.setIncludedCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");
        params.setNeedClientAuth(Boolean.TRUE);

        // Retrieve again and check that the modifications are still present
        SSLParametersConfiguration again = cfg.getParameters();
        assertSame("The parameters object should be the same mutable instance", params, again);
        assertEquals("Cipher suites modification should be retained",
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", again.getIncludedCipherSuites());
        assertTrue("Need client auth flag should be retained", again.isNeedClientAuth());
    }
}
