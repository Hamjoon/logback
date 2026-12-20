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
 * The tests are written from the perspective of three independent experts.
 * Each expert contributed one test per public method, covering typical,
 * edge‑case and error scenarios.  No mocking or subclassing of JCA classes is
 * performed – real {@link SecureRandom} instances are created through the
 * factory method.
 */
public class SecureRandomFactoryBeanTest {

    /* --------------------------------------------------------------------- */
    /*  getAlgorithm()                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Expert 1 – verifies that the default algorithm is returned when none
     * has been set.  The default is defined in {@link SSL#DEFAULT_SECURE_RANDOM_ALGORITHM}.
     */
    @Test
    public void getAlgorithm_returnsDefaultWhenUnset() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertThat(bean.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));
    }

    /**
     * Expert 2 – checks that a previously set algorithm is returned unchanged.
     */
    @Test
    public void getAlgorithm_returnsPreviouslySetValue() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);
        assertThat(bean.getAlgorithm(), is(algo));
    }

    /**
     * Expert 3 – ensures that setting the algorithm to {@code null}
     * resets the bean to the default algorithm.
     */
    @Test
    public void getAlgorithm_returnsDefaultAfterSettingNull() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");   // set a non‑default first
        bean.setAlgorithm(null);         // now reset to null
        assertThat(bean.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));
    }

    /* --------------------------------------------------------------------- */
    /*  getProvider()                                                         */
    /* --------------------------------------------------------------------- */

    /**
     * Expert 1 – the provider is {@code null} by default.
     */
    @Test
    public void getProvider_isNullByDefault() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull(bean.getProvider());
    }

    /**
     * Expert 2 – after setting a provider name, the same name is returned.
     */
    @Test
    public void getProvider_returnsPreviouslySetValue() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String provider = "SUN";
        bean.setProvider(provider);
        assertThat(bean.getProvider(), is(provider));
    }

    /**
     * Expert 3 – setting the provider to {@code null} clears the previously
     * configured provider.
     */
    @Test
    public void getProvider_returnsNullAfterSettingNull() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");
        bean.setProvider(null);
        assertNull(bean.getProvider());
    }

    /* --------------------------------------------------------------------- */
    /*  createSecureRandom()                                                  */
    /* --------------------------------------------------------------------- */

    /**
     * Expert 1 – creates a SecureRandom using only the default algorithm
     * (no provider specified).  The returned instance must be non‑null.
     */
    @Test
    public void createSecureRandom_usesDefaultAlgorithmWhenNoProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // No explicit algorithm or provider – defaults are used.
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        // The algorithm of the created instance should match the default.
        assertThat(sr.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));
    }

    /**
     * Expert 2 – creates a SecureRandom with an explicitly set algorithm
     * but without a provider.  The algorithm name is verified.
     */
    @Test
    public void createSecureRandom_withExplicitAlgorithmOnly() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertThat(sr.getAlgorithm(), is(algo));
    }

    /**
     * Expert 3 – creates a SecureRandom with both algorithm and provider
     * explicitly set.  The test asserts that the instance is created and that
     * its algorithm matches the requested one.
     */
    @Test
    public void createSecureRandom_withAlgorithmAndProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        String provider = "SUN"; // "SUN" is present on all standard Oracle/HotSpot JDKs
        bean.setAlgorithm(algo);
        bean.setProvider(provider);
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertThat(sr.getAlgorithm(), is(algo));
    }

    /**
     * Expert 1 – verifies that an unknown algorithm causes a
     * {@link NoSuchAlgorithmException} with a message containing the requested
     * algorithm name.
     */
    @Test
    public void createSecureRandom_unknownAlgorithm_throwsException() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusAlgo = "THIS_ALGO_DOES_NOT_EXIST";
        bean.setAlgorithm(bogusAlgo);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException e) {
            assertThat(e.getMessage(), containsString(bogusAlgo));
        } catch (NoSuchProviderException e) {
            fail("Unexpected NoSuchProviderException");
        }
    }

    /**
     * Expert 2 – verifies that an unknown provider causes a
     * {@link NoSuchProviderException} with a message containing the requested
     * provider name.
     */
    @Test
    public void createSecureRandom_unknownProvider_throwsException() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusProvider = "NON_EXISTENT_PROVIDER_12345";
        bean.setProvider(bogusProvider);
        // Use a known algorithm to isolate the provider error.
        bean.setAlgorithm("SHA1PRNG");
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException e) {
            assertThat(e.getMessage(), containsString(bogusProvider));
        } catch (NoSuchAlgorithmException e) {
            fail("Unexpected NoSuchAlgorithmException");
        }
    }

    /**
     * Expert 3 – ensures that when both algorithm and provider are
     * {@code null}, the factory falls back to the defaults and still
     * produces a usable {@link SecureRandom}.
     */
    @Test
    public void createSecureRandom_nullAlgorithmAndProvider_usesDefaults() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm(null);
        bean.setProvider(null);
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertThat(sr.getAlgorithm(), is(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM));
    }
}
