package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Assume;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

/**
 * Unit tests for {@link TrustManagerFactoryFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public getter / setter behavior.</li>
 *   <li>Creation of a {@link TrustManagerFactory} using default configuration.</li>
 *   <li>Creation with a custom algorithm.</li>
 *   <li>Creation with a custom provider (when a known provider is available).</li>
 *   <li>Exception handling for unknown providers and algorithms.</li>
 *   <li>Edge‑cases such as empty algorithm strings.</li>
 * </ul>
 */
public class TrustManagerFactoryFactoryBeanTest {

    private TrustManagerFactoryFactoryBean bean;

    @Before
    public void setUp() {
        bean = new TrustManagerFactoryFactoryBean();
    }

    /**
     * List of public methods (extracted from the class under test):
     *
     * <pre>
     * public TrustManagerFactory createTrustManagerFactory()
     *         throws NoSuchProviderException, NoSuchAlgorithmException
     *
     * public String getAlgorithm()
     *
     * public void setAlgorithm(String algorithm)
     *
     * public String getProvider()
     *
     * public void setProvider(String provider)
     * </pre>
     */

    /* --------------------------------------------------------------------- */
    /* Basic getter / setter tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetAlgorithm() {
        String algo = "PKIX";
        bean.setAlgorithm(algo);
        assertEquals(algo, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetProvider() {
        String provider = "SunJSSE";
        bean.setProvider(provider);
        assertEquals(provider, bean.getProvider());
    }

    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        // No algorithm set – should fall back to the JRE default.
        String defaultAlgo = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals(defaultAlgo, bean.getAlgorithm());
    }

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        assertNull(bean.getProvider());
    }

    /* --------------------------------------------------------------------- */
    /* Creation with default configuration                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateTrustManagerFactoryWithDefaults()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        // No algorithm/provider configured – defaults are used.
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }

    /* --------------------------------------------------------------------- */
    /* Creation with a custom (valid) algorithm                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateTrustManagerFactoryWithCustomAlgorithm()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        String algo = TrustManagerFactory.getDefaultAlgorithm(); // known to exist
        bean.setAlgorithm(algo);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(algo, tmf.getAlgorithm());
    }

    /* --------------------------------------------------------------------- */
    /* Creation with a custom (valid) provider                                 */
    /* --------------------------------------------------------------------- */

    /**
     * Finds a provider that supports {@link TrustManagerFactory}.
     * Returns null if none can be found (unlikely on a standard JDK).
     */
    private static String findSupportedProvider() {
        String desiredAlgo = TrustManagerFactory.getDefaultAlgorithm();
        for (Provider p : Security.getProviders()) {
            try {
                TrustManagerFactory.getInstance(desiredAlgo, p.getName());
                return p.getName(); // this provider can create the default algorithm
            } catch (Exception ignored) {
                // continue searching
            }
        }
        return null;
    }

    @Test
    public void testCreateTrustManagerFactoryWithCustomProvider()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        String provider = findSupportedProvider();
        Assume.assumeTrue("No suitable provider found on this JVM – test skipped", provider != null);

        bean.setProvider(provider);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        // The algorithm used should be the default one when none is set explicitly.
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
    }

    /* --------------------------------------------------------------------- */
    /* Edge case: unknown provider                                            */
    /* --------------------------------------------------------------------- */

    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactoryWithUnknownProvider()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        bean.setProvider("com.example.nonexistent.Provider");
        // Using the default algorithm; the provider name is bogus → exception.
        bean.createTrustManagerFactory();
    }

    /* --------------------------------------------------------------------- */
    /* Edge case: unknown algorithm                                           */
    /* --------------------------------------------------------------------- */

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithUnknownAlgorithm()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        bean.setAlgorithm("NON_EXISTENT_ALGO_12345");
        // Provider not set → default provider is used → exception.
        bean.createTrustManagerFactory();
    }

    /* --------------------------------------------------------------------- */
    /* Edge case: unknown algorithm with a valid provider                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateTrustManagerFactoryWithValidProviderAndUnknownAlgorithm()
            throws NoSuchProviderException {
        String provider = findSupportedProvider();
        Assume.assumeTrue("No suitable provider found – test skipped", provider != null);

        bean.setProvider(provider);
        bean.setAlgorithm("NON_EXISTENT_ALGO_12345");
        try {
            bean.createTrustManagerFactory();
            fail("Expected NoSuchAlgorithmException to be thrown");
        } catch (NoSuchAlgorithmException e) {
            // Expected path
            assertThat(e.getMessage(), containsString("NON_EXISTENT_ALGO_12345"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* Edge case: empty algorithm string (treated as invalid)                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateTrustManagerFactoryWithEmptyAlgorithm()
            throws NoSuchProviderException {
        bean.setAlgorithm("");
        try {
            bean.createTrustManagerFactory();
            fail("Expected NoSuchAlgorithmException for empty algorithm");
        } catch (NoSuchAlgorithmException e) {
            // The JDK typically throws this exception for empty algorithm names.
            assertThat(e.getMessage(), anyOf(
                    containsString("empty"),
                    containsString("Algorithm")
            ));
        }
    }
}
