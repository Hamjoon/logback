package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link KeyManagerFactoryFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic getters / setters.</li>
 *   <li>Default‑algorithm handling.</li>
 *   <li>Creation of {@link KeyManagerFactory} with and without a provider.</li>
 *   <li>Edge cases – null values, unknown algorithms, unknown providers.</li>
 * </ul>
 *
 * No mocking is used – all objects are created via the real JDK APIs.
 */
public class KeyManagerFactoryFactoryBeanTest {

    /* --------------------------------------------------------------------- */
    /*  1.  Getter / Setter tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // No algorithm set → should fall back to the JDK default
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String customAlg = "SunX509";                     // widely available
        bean.setAlgorithm(customAlg);
        assertEquals(customAlg, bean.getAlgorithm());

        // Reset to null → default algorithm again
        bean.setAlgorithm(null);
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String providerName = "SUN";                     // typical provider name
        bean.setProvider(providerName);
        assertEquals(providerName, bean.getProvider());

        // Reset to null → getter returns null
        bean.setProvider(null);
        assertNull(bean.getProvider());
    }

    /* --------------------------------------------------------------------- */
    /*  2.  createKeyManagerFactory – happy path (no provider)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateKeyManagerFactoryWithoutProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // We rely on the default algorithm; no provider is set.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        // The algorithm used inside the factory must be the default one.
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), kmf.getAlgorithm());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  createKeyManagerFactory – happy path (with a valid provider)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateKeyManagerFactoryWithValidProvider() throws Exception {
        // Find a provider that actually implements the default KeyManagerFactory algorithm.
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        Provider suitableProvider = null;

        for (Provider p : Security.getProviders()) {
            if (p.getService("KeyManagerFactory", defaultAlg) != null) {
                suitableProvider = p;
                break;
            }
        }

        // If the runtime does not have such a provider, skip the test – it is not a failure of the bean.
        Assume.assumeTrue("No provider found that supports KeyManagerFactory with algorithm " + defaultAlg,
                suitableProvider != null);

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(defaultAlg);
        bean.setProvider(suitableProvider.getName());

        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertEquals(defaultAlg, kmf.getAlgorithm());
        // The provider used by the factory should be the one we set.
        assertEquals(suitableProvider.getName(), kmf.getProvider().getName());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Edge cases – unknown algorithm                                  */
    /* --------------------------------------------------------------------- */

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateKeyManagerFactoryWithUnknownAlgorithm() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("ThisAlgorithmDoesNotExist");
        // No provider – the JDK will look in the default providers and fail.
        bean.createKeyManagerFactory();
    }

    /* --------------------------------------------------------------------- */
    /*  5.  Edge cases – unknown provider                                    */
    /* --------------------------------------------------------------------- */

    @Test(expected = NoSuchProviderException.class)
    public void testCreateKeyManagerFactoryWithUnknownProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // Use a known algorithm to ensure the failure is due to the provider, not the algorithm.
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        bean.setProvider("ThisProviderDoesNotExist");
        bean.createKeyManagerFactory();
    }

    /* --------------------------------------------------------------------- */
    /*  6.  Combination: null algorithm with explicit provider (should use   */
    /*      default algorithm)                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateKeyManagerFactoryWithNullAlgorithmAndValidProvider() throws Exception {
        // Locate a provider that supports the default algorithm (same logic as test 3)
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        Provider suitableProvider = null;
        for (Provider p : Security.getProviders()) {
            if (p.getService("KeyManagerFactory", defaultAlg) != null) {
                suitableProvider = p;
                break;
            }
        }
        Assume.assumeTrue("No suitable provider for default algorithm", suitableProvider != null);

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(null); // explicitly null
        bean.setProvider(suitableProvider.getName());

        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull(kmf);
        assertEquals(defaultAlg, kmf.getAlgorithm());
        assertEquals(suitableProvider.getName(), kmf.getProvider().getName());
    }
}
