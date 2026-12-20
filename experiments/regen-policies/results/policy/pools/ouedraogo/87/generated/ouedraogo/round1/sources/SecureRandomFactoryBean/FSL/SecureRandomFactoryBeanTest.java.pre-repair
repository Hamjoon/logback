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
     * Verify that {@link SecureRandomFactoryBean#getAlgorithm()} returns the
     * default algorithm when none has been set, and that the default matches the
     * constant defined in {@link SSL}.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenUnset() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull("algorithm field should be null initially", 
                   getPrivateField(bean, "algorithm"));
        assertEquals("Should return SSL default algorithm",
                     SSL.DEFAULT_SECURE_RANDOM_ALGORITHM,
                     bean.getAlgorithm());
    }

    /**
     * Verify that setting an explicit algorithm changes the value returned by
     * {@link SecureRandomFactoryBean#getAlgorithm()}.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = SSL.DEFAULT_SECURE_RANDOM_ALGORITHM; // e.g. "SHA1PRNG"
        bean.setAlgorithm(algo);
        assertEquals(algo, bean.getAlgorithm());
    }

    /**
     * Verify that {@link SecureRandomFactoryBean#getProvider()} returns null when
     * no provider has been set, and that {@link SecureRandomFactoryBean#setProvider(String)}
     * correctly stores the value.
     */
    @Test
    public void testProviderGetterSetter() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull("Provider should be null initially", bean.getProvider());

        String providerName = getFirstProviderName();
        bean.setProvider(providerName);
        assertEquals(providerName, bean.getProvider());

        // Reset to null
        bean.setProvider(null);
        assertNull(bean.getProvider());
    }

    /**
     * Create a SecureRandom using the default algorithm and no provider.
     * The resulting instance must be non‑null and must use the expected algorithm.
     */
    @Test
    public void testCreateSecureRandomWithDefaults() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull("SecureRandom instance should not be null", sr);
        assertEquals("Algorithm should match default",
                     SSL.DEFAULT_SECURE_RANDOM_ALGORITHM,
                     sr.getAlgorithm());
    }

    /**
     * Create a SecureRandom with an explicit algorithm but without a provider.
     */
    @Test
    public void testCreateSecureRandomWithExplicitAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = SSL.DEFAULT_SECURE_RANDOM_ALGORITHM;
        bean.setAlgorithm(algo);
        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals(algo, sr.getAlgorithm());
    }

    /**
     * Create a SecureRandom with both a valid algorithm and a valid provider.
     */
    @Test
    public void testCreateSecureRandomWithAlgorithmAndProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algo = SSL.DEFAULT_SECURE_RANDOM_ALGORITHM;
        String provider = getFirstProviderName();

        bean.setAlgorithm(algo);
        bean.setProvider(provider);

        SecureRandom sr = bean.createSecureRandom();
        assertNotNull(sr);
        assertEquals(algo, sr.getAlgorithm());

        // Verify that the provider used by SecureRandom matches the one we asked for
        Provider actualProvider = sr.getProvider();
        assertNotNull(actualProvider);
        assertEquals(provider, actualProvider.getName());
    }

    /**
     * Request a SecureRandom with an unknown provider – expect
     * {@link NoSuchProviderException} with a helpful message.
     */
    @Test
    public void testCreateSecureRandomWithUnknownProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM);
        bean.setProvider("NON_EXISTENT_PROVIDER_12345");

        try {
            bean.createSecureRandom();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException ex) {
            assertTrue("Exception message should contain provider name",
                       ex.getMessage().contains("NON_EXISTENT_PROVIDER_12345"));
        } catch (NoSuchAlgorithmException ex) {
            fail("Unexpected NoSuchAlgorithmException: " + ex.getMessage());
        }
    }

    /**
     * Request a SecureRandom with an unknown algorithm – expect
     * {@link NoSuchAlgorithmException} with a helpful message.
     */
    @Test
    public void testCreateSecureRandomWithUnknownAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setAlgorithm("NON_EXISTENT_ALGO_67890");
        // No provider is set – default provider will be used
        try {
            bean.createSecureRandom();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue("Exception message should contain algorithm name",
                       ex.getMessage().contains("NON_EXISTENT_ALGO_67890"));
        } catch (NoSuchProviderException ex) {
            fail("Unexpected NoSuchProviderException: " + ex.getMessage());
        }
    }

    /**
     * Helper that returns the name of the first available provider in the
     * runtime environment. This is guaranteed to be a valid provider name.
     */
    private static String getFirstProviderName() {
        Provider[] providers = Security.getProviders();
        assertTrue("At least one security provider must be available", providers.length > 0);
        return providers[0].getName();
    }

    /**
     * Reflection helper to read the private field *algorithm* from the bean.
     * Used only for the very first test to confirm the internal state before
     * any mutator is invoked.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
