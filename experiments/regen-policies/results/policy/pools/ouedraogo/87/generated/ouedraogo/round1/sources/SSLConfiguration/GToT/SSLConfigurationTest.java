package ch.qos.logback.core.net.ssl;
import ch.qos.logback.core.spi.ContextAwareBase;


import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;
import java.security.KeyManagementException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLConfiguration}.
 *
 * The suite covers:
 *   • Basic contract of the two public methods declared in SSLConfiguration.
 *   • Edge‑case handling (null assignments, lazy initialisation, overwrite).
 *   • Simple sanity checks for the inherited getters/setters of
 *     {@link SSLContextFactoryBean}.
 *
 * No external mocking frameworks are used – real objects are instantiated
 * directly as required by the assignment constraints.
 */
public class SSLConfigurationTest {

    /* --------------------------------------------------------------
     *  Tests for the methods declared in SSLConfiguration
     * -------------------------------------------------------------- */

    @Test
    public void testGetParametersCreatesDefaultWhenNull() {
        SSLConfiguration cfg = new SSLConfiguration();
        SSLParametersConfiguration params = cfg.getParameters();
        assertNotNull("Default parameters should be created", params);
        assertTrue(params instanceof SSLParametersConfiguration);
    }

    @Test
    public void testGetParametersReturnsSameInstance() {
        SSLConfiguration cfg = new SSLConfiguration();
        SSLParametersConfiguration p1 = cfg.getParameters();
        SSLParametersConfiguration p2 = cfg.getParameters();
        assertSame("Subsequent calls must return the same instance", p1, p2);
    }

    @Test
    public void testSetParametersAssignsCustomInstance() {
        SSLConfiguration cfg = new SSLConfiguration();
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        cfg.setParameters(custom);
        assertSame("Getter should return the custom instance that was set",
                   custom, cfg.getParameters());
    }

    @Test
    public void testSetParametersNullResetsToDefault() {
        SSLConfiguration cfg = new SSLConfiguration();
        SSLParametersConfiguration first = cfg.getParameters(); // creates default
        cfg.setParameters(null);                                 // reset to null
        SSLParametersConfiguration afterReset = cfg.getParameters();
        assertNotNull("Getter must create a new default after null assignment", afterReset);
        assertNotSame("New instance must be different from the previous default",
                      first, afterReset);
    }

    /* --------------------------------------------------------------
     *  Simple sanity checks for inherited properties (no special logic)
     * -------------------------------------------------------------- */

    @Test
    public void testProtocolSetterGetter() {
        SSLConfiguration cfg = new SSLConfiguration();
        assertNull("Initial protocol should be null", cfg.getProtocol());
        cfg.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", cfg.getProtocol());
    }

    @Test
    public void testProviderSetterGetter() {
        SSLConfiguration cfg = new SSLConfiguration();
        assertNull("Initial provider should be null", cfg.getProvider());
        cfg.setProvider("SunJSSE");
        assertEquals("SunJSSE", cfg.getProvider());
    }

    @Test
    public void testKeyStoreSetterGetter() {
        SSLConfiguration cfg = new SSLConfiguration();
        assertNull("Initial keyStore should be null", cfg.getKeyStore());
        KeyStoreFactoryBean ks = new KeyStoreFactoryBean();
        cfg.setKeyStore(ks);
        assertSame(ks, cfg.getKeyStore());
    }

    @Test
    public void testTrustStoreSetterGetter() {
        SSLConfiguration cfg = new SSLConfiguration();
        assertNull("Initial trustStore should be null", cfg.getTrustStore());
        KeyStoreFactoryBean ts = new KeyStoreFactoryBean();
        cfg.setTrustStore(ts);
        assertSame(ts, cfg.getTrustStore());
    }

    @Test
    public void testSecureRandomSetterGetter() {
        SSLConfiguration cfg = new SSLConfiguration();
        assertNull("Initial secureRandom should be null", cfg.getSecureRandom());
        SecureRandomFactoryBean sr = new SecureRandomFactoryBean();
        cfg.setSecureRandom(sr);
        assertSame(sr, cfg.getSecureRandom());
    }

    @Test
    public void testKeyManagerFactorySetterGetter() {
        SSLConfiguration cfg = new SSLConfiguration();
        assertNull("Initial keyManagerFactory should be null", cfg.getKeyManagerFactory());
        KeyManagerFactoryFactoryBean kmf = new KeyManagerFactoryFactoryBean();
        cfg.setKeyManagerFactory(kmf);
        assertSame(kmf, cfg.getKeyManagerFactory());
    }

    @Test
    public void testTrustManagerFactorySetterGetter() {
        SSLConfiguration cfg = new SSLConfiguration();
        assertNull("Initial trustManagerFactory should be null", cfg.getTrustManagerFactory());
        TrustManagerFactoryFactoryBean tmf = new TrustManagerFactoryFactoryBean();
        cfg.setTrustManagerFactory(tmf);
        assertSame(tmf, cfg.getTrustManagerFactory());
    }

    /* --------------------------------------------------------------
     *  Basic sanity test for createContext – ensures no unexpected
     *  checked exceptions leak when using the default configuration.
     * -------------------------------------------------------------- */
    @Test
    public void testCreateContextDoesNotThrow() throws NoSuchProviderException,
                                                       NoSuchAlgorithmException,
                                                       KeyManagementException,
                                                       UnrecoverableKeyException,
                                                       KeyStoreException,
                                                       CertificateException {
        SSLConfiguration cfg = new SSLConfiguration();
        // ContextAwareBase is a concrete implementation of ContextAware
        ContextAwareBase dummyContext = new ContextAwareBase() {};
        SSLContext ctx = cfg.createContext(dummyContext);
        assertNotNull("createContext should return a non‑null SSLContext", ctx);
    }
}
