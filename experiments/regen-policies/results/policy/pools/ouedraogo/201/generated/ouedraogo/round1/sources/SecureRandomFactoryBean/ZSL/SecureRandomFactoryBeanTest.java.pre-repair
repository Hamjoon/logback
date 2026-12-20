package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

/**
 * Unit tests for {@link SecureRandomFactoryBean}.
 */
public class SecureRandomFactoryBeanTest {

    /**
     * Verify that the default algorithm is returned when none is set.
     */
    @Test
    public void testDefaultAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertThat(bean.getAlgorithm(), is(equalTo(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM)));
        assertNull("Provider should be null by default", bean.getProvider());
    }

    /**
     * Verify that a custom algorithm can be set and retrieved.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);
        assertThat(bean.getAlgorithm(), is(equalTo(algo)));
    }

    /**
     * Verify that a custom provider can be set and retrieved.
     */
    @Test
    public void testSetAndGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String provider = "SUN";
        bean.setProvider(provider);
        assertThat(bean.getProvider(), is(equalTo(provider)));
    }

    /**
     * Creating a SecureRandom with default configuration should succeed.
     */
    @Test
    public void testCreateSecureRandomWithDefaults() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should not be null", sr);
        // The algorithm used is the default; we just ensure no exception is thrown.
    }

    /**
     * Creating a SecureRandom with a valid custom algorithm should succeed.
     */
    @Test
    public void testCreateSecureRandomWithCustomAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should not be null", sr);
    }

    /**
     * Creating a SecureRandom with a valid algorithm and provider should succeed.
     */
    @Test
    public void testCreateSecureRandomWithAlgorithmAndProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        bean.setProvider("SUN");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should not be null", sr);
    }

    /**
     * When an unknown algorithm is requested, a NoSuchAlgorithmException is thrown
     * with a message that contains the algorithm name.
     */
    @Test
    public void testCreateSecureRandomWithInvalidAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusAlgo = "THIS_ALGO_DOES_NOT_EXIST";
        bean.setAlgorithm(bogusAlgo);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException to be thrown");
        } catch (NoSuchAlgorithmException ex) {
            assertThat(ex.getMessage(), containsString(bogusAlgo));
        } catch (NoSuchProviderException ex) {
            fail("Unexpected NoSuchProviderException: " + ex.getMessage());
        }
    }

    /**
     * When an unknown provider is specified, a NoSuchProviderException is thrown
     * with a message that contains the provider name.
     */
    @Test
    public void testCreateSecureRandomWithInvalidProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusProvider = "THIS_PROVIDER_DOES_NOT_EXIST";
        bean.setProvider(bogusProvider);
        // Use a valid algorithm (default) to isolate the provider error.
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException to be thrown");
        } catch (NoSuchProviderException ex) {
            assertThat(ex.getMessage(), containsString(bogusProvider));
        } catch (NoSuchAlgorithmException ex) {
            fail("Unexpected NoSuchAlgorithmException: " + ex.getMessage());
        }
    }

    /**
     * Verify that when a provider is set but algorithm is left null,
     * the default algorithm is used together with the custom provider.
     */
    @Test
    public void testCreateSecureRandomWithDefaultAlgorithmAndCustomProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should not be null", sr);
        // No further assertions – success means default algorithm + custom provider worked.
    }
}
