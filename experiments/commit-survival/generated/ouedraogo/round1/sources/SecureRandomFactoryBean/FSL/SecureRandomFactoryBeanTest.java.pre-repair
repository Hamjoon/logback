package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import java.security.Security;
import java.security.Provider;

/**
 * Unit tests for {@link SecureRandomFactoryBean}.
 */
public class SecureRandomFactoryBeanTest {

    /**
     * When no algorithm is set, the bean should return the default algorithm
     * defined in {@link SSL#DEFAULT_SECURE_RANDOM_ALGORITHM}.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());
    }

    /**
     * Setting an algorithm should be reflected by {@link #getAlgorithm()}.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);
        assertEquals(algo, bean.getAlgorithm());
    }

    /**
     * By default the provider is {@code null}.
     */
    @Test
    public void testGetProviderDefaultsToNull() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull(bean.getProvider());
    }

    /**
     * Setting a provider name should be reflected by {@link #getProvider()}.
     */
    @Test
    public void testSetAndGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String provider = "SUN";
        bean.setProvider(provider);
        assertEquals(provider, bean.getProvider());
    }

    /**
     * Creating a {@link SecureRandom} with the default configuration should succeed.
     */
    @Test
    public void testCreateSecureRandomWithDefaults() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        // The algorithm of the created instance should match the default.
        assertEquals(bean.getAlgorithm(), sr.getAlgorithm());
    }

    /**
     * Creating a {@link SecureRandom} with a valid custom algorithm (no provider)
     * should succeed.
     */
    @Test
    public void testCreateSecureRandomWithValidCustomAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }

    /**
     * Creating a {@link SecureRandom} with an invalid algorithm must throw
     * {@link NoSuchAlgorithmException} whose message contains the requested algorithm.
     */
    @Test
    public void testCreateSecureRandomWithInvalidAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String bogusAlgo = "completely.not.a.real.Algo";
        bean.setAlgorithm(bogusAlgo);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException ex) {
            assertThat(ex.getMessage(), org.hamcrest.Matchers.containsString(bogusAlgo));
        } catch (Exception ex) {
            fail("Unexpected exception type: " + ex);
        }
    }

    /**
     * Creating a {@link SecureRandom} with an invalid provider must throw
     * {@link NoSuchProviderException} whose message contains the requested provider.
     */
    @Test
    public void testCreateSecureRandomWithInvalidProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG"); // known good algorithm
        String bogusProvider = "completely.not.a.real.Provider";
        bean.setProvider(bogusProvider);
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException ex) {
            assertThat(ex.getMessage(), org.hamcrest.Matchers.containsString(bogusProvider));
        } catch (Exception ex) {
            fail("Unexpected exception type: " + ex);
        }
    }

    /**
     * Creating a {@link SecureRandom} with a valid provider (the first provider
     * returned by {@link Security#getProviders()}) should succeed.
     */
    @Test
    public void testCreateSecureRandomWithValidProvider() throws Exception {
        Provider[] providers = Security.getProviders();
        assertTrue("At least one security provider must be installed", providers.length > 0);
        String validProvider = providers[0].getName();

        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("SHA1PRNG"); // algorithm known to be supported by most providers
        bean.setProvider(validProvider);

        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        // The provider name of the created SecureRandom should match the one we asked for.
        assertEquals(validProvider, sr.getProvider().getName());
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }

    /**
     * When a provider is set but the algorithm is left {@code null},
     * the bean should fall back to the default algorithm while still using the
     * supplied provider.
     */
    @Test
    public void testCreateSecureRandomWithProviderAndDefaultAlgorithm() throws Exception {
        Provider[] providers = Security.getProviders();
        assertTrue(providers.length > 0);
        String validProvider = providers[0].getName();

        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider(validProvider);
        // do NOT set algorithm – let the bean use the default
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals(validProvider, sr.getProvider().getName());
        assertEquals(bean.getAlgorithm(), sr.getAlgorithm());
    }
}
