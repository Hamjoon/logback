package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import java.security.Security;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecureRandomFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour for {@code algorithm} and {@code provider}.</li>
 *   <li>Default values when properties are not set.</li>
 *   <li>Successful creation of {@link SecureRandom} instances with various configurations.</li>
 *   <li>Proper exception handling for unknown algorithms and providers.</li>
 * </ul>
 */
public class SecureRandomFactoryBeanTest {

    /* ---------------------------------------------------------------------- */
    /*  getAlgorithm() / setAlgorithm(String)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertEquals("Algorithm should default to SSL.DEFAULT_SECURE_RANDOM_ALGORITHM",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);
        assertEquals("Algorithm getter should return the value set via setter", algo, bean.getAlgorithm());
    }

    @Test
    public void testSetAlgorithmToNullFallsBackToDefault() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm(null);
        assertEquals("When algorithm is set to null, getter should return default",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }

    /* ---------------------------------------------------------------------- */
    /*  getProvider() / setProvider(String)                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull("Provider should be null when not set", bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String provider = "SUN";
        bean.setProvider(provider);
        assertEquals("Provider getter should return the value set via setter", provider, bean.getProvider());
    }

    @Test
    public void testSetProviderToNullResultsInNull() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", bean.getProvider());
    }

    /* ---------------------------------------------------------------------- */
    /*  createSecureRandom() – happy path                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateSecureRandomWithDefaults() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should be created with default configuration", sr);
    }

    @Test
    public void testCreateSecureRandomWithExplicitAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should be created when algorithm is set", sr);
    }

    @Test
    public void testCreateSecureRandomWithAlgorithmAndValidProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        // Use the first available provider name – it is guaranteed to exist.
        String firstProvider = Security.getProviders()[0].getName();
        bean.setProvider(firstProvider);
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should be created with algorithm and valid provider", sr);
    }

    /* ---------------------------------------------------------------------- */
    /*  createSecureRandom() – error handling                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateSecureRandomWithInvalidAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException for unknown algorithm");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue("Exception message should contain the unknown algorithm name",
                    ex.getMessage().contains("THIS_ALGORITHM_DOES_NOT_EXIST"));
        } catch (NoSuchProviderException ex) {
            fail("Unexpected NoSuchProviderException: " + ex.getMessage());
        }
    }

    @Test
    public void testCreateSecureRandomWithInvalidProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        // Use a known algorithm so the failure is due to provider, not algorithm.
        bean.setAlgorithm("SHA1PRNG");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException for unknown provider");
        } catch (NoSuchProviderException ex) {
            assertTrue("Exception message should contain the unknown provider name",
                    ex.getMessage().contains("THIS_PROVIDER_DOES_NOT_EXIST"));
        } catch (NoSuchAlgorithmException ex) {
            fail("Unexpected NoSuchAlgorithmException: " + ex.getMessage());
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Combined setter/getter verification after successful creation          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateSecureRandomThenVerifyGetters() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        String provider = Security.getProviders()[0].getName();
        bean.setAlgorithm(algo);
        bean.setProvider(provider);

        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals(algo, bean.getAlgorithm());
        assertEquals(provider, bean.getProvider());
    }
}
