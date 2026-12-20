package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecureRandomFactoryBean}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Default behaviour when no algorithm or provider is set.</li>
 *   <li>Explicit algorithm and/or provider handling.</li>
 *   <li>Getter / setter contracts, including {@code null} handling.</li>
 *   <li>Correct exception types and messages for unknown algorithm / provider.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used – real {@link SecureRandom}
 * instances are created via the JCA factories.
 */
public class SecureRandomFactoryBeanTest {

    /**
     * Helper that creates a fresh factory bean for each test.
     */
    private SecureRandomFactoryBean newFactory() {
        return new SecureRandomFactoryBean();
    }

    /* -------------------------------------------------------------
     *  Tests for getAlgorithm() / setAlgorithm()
     * ------------------------------------------------------------- */

    @Test
    public void getAlgorithm_returnsDefaultWhenNotSet() {
        SecureRandomFactoryBean bean = newFactory();
        assertThat(bean.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));
    }

    @Test
    public void setAlgorithm_thenGetAlgorithm_returnsSameValue() {
        SecureRandomFactoryBean bean = newFactory();
        String alg = "SHA1PRNG";
        bean.setAlgorithm(alg);
        assertThat(bean.getAlgorithm(), is(alg));
    }

    @Test
    public void setAlgorithm_null_thenGetAlgorithm_returnsDefault() {
        SecureRandomFactoryBean bean = newFactory();
        bean.setAlgorithm(null);
        assertThat(bean.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));
    }

    /* -------------------------------------------------------------
     *  Tests for getProvider() / setProvider()
     * ------------------------------------------------------------- */

    @Test
    public void getProvider_returnsNullWhenNotSet() {
        SecureRandomFactoryBean bean = newFactory();
        assertNull(bean.getProvider());
    }

    @Test
    public void setProvider_thenGetProvider_returnsSameValue() {
        SecureRandomFactoryBean bean = newFactory();
        String prov = "SUN";
        bean.setProvider(prov);
        assertThat(bean.getProvider(), is(prov));
    }

    @Test
    public void setProvider_null_thenGetProvider_returnsNull() {
        SecureRandomFactoryBean bean = newFactory();
        bean.setProvider(null);
        assertNull(bean.getProvider());
    }

    /* -------------------------------------------------------------
     *  Tests for createSecureRandom()
     * ------------------------------------------------------------- */

    @Test
    public void createSecureRandom_usesDefaultAlgorithmWhenNoneSet() throws Exception {
        SecureRandomFactoryBean bean = newFactory();
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        // The algorithm used by the instance is not directly exposed,
        // but we can verify that no exception was thrown and an instance
        // of SecureRandom was returned.
    }

    @Test
    public void createSecureRandom_usesExplicitAlgorithmWithoutProvider() throws Exception {
        SecureRandomFactoryBean bean = newFactory();
        bean.setAlgorithm("SHA1PRNG"); // widely available
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void createSecureRandom_usesExplicitAlgorithmAndProvider() throws Exception {
        SecureRandomFactoryBean bean = newFactory();
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("SUN"); // "SUN" is present on standard Oracle/HotSpot JDKs
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void createSecureRandom_unknownAlgorithm_throwsNoSuchAlgorithmException() {
        SecureRandomFactoryBean bean = newFactory();
        String bogusAlg = "NON_EXISTENT_ALG_12345";
        bean.setAlgorithm(bogusAlg);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException to be thrown");
        } catch (NoSuchAlgorithmException ex) {
            assertThat(ex.getMessage(), containsString(bogusAlg));
        } catch (NoSuchProviderException ex) {
            fail("Unexpected NoSuchProviderException: " + ex.getMessage());
        }
    }

    @Test
    public void createSecureRandom_unknownProvider_throwsNoSuchProviderException() {
        SecureRandomFactoryBean bean = newFactory();
        bean.setProvider("NON_EXISTENT_PROVIDER_67890");
        // Keep algorithm valid (default or known)
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException to be thrown");
        } catch (NoSuchProviderException ex) {
            assertThat(ex.getMessage(), containsString("NON_EXISTENT_PROVIDER_67890"));
        } catch (NoSuchAlgorithmException ex) {
            fail("Unexpected NoSuchAlgorithmException: " + ex.getMessage());
        }
    }

    @Test
    public void createSecureRandom_nullAlgorithmFallsBackToDefault() throws Exception {
        SecureRandomFactoryBean bean = newFactory();
        bean.setAlgorithm(null); // explicit null
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void createSecureRandom_nullProviderFallsBackToDefaultProvider() throws Exception {
        SecureRandomFactoryBean bean = newFactory();
        bean.setProvider(null);
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void createSecureRandom_algorithmAndProviderBothNull_usesDefaultAll() throws Exception {
        SecureRandomFactoryBean bean = newFactory();
        bean.setAlgorithm(null);
        bean.setProvider(null);
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
    }
}
