package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import java.security.Provider;
import java.security.Security;

import static org.junit.Assert.*;

public class SecureRandomFactoryBeanTest {

    /**
     * Helper to obtain a known provider name that is guaranteed to exist on the
     * current JVM.  The first provider returned by {@link Security#getProviders()}
     * is used.
     */
    private static String getFirstProviderName() {
        Provider[] providers = Security.getProviders();
        assertNotNull("JVM must have at least one security provider", providers);
        assertTrue("At least one provider should be available", providers.length > 0);
        return providers[0].getName();
    }

    /**
     * Test that when no algorithm or provider is configured, the factory creates
     * a SecureRandom instance using the default algorithm defined in {@link SSL}.
     */
    @Test
    public void testCreateSecureRandomWithDefaults() throws Exception {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();

        // No explicit configuration
        SecureRandom sr = factory.createSecureRandom();

        assertNotNull("SecureRandom should not be null with defaults", sr);
        assertEquals("Algorithm used should be the default one",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM,
                factory.getAlgorithm());
        assertNull("Provider should be null with defaults", factory.getProvider());
    }

    /**
     * Test that setting a valid algorithm (e.g., SHA1PRNG) without a provider
     * creates a SecureRandom instance using that algorithm.
     */
    @Test
    public void testCreateSecureRandomWithAlgorithmOnly() throws Exception {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();
        factory.setAlgorithm("SHA1PRNG");

        SecureRandom sr = factory.createSecureRandom();

        assertNotNull("SecureRandom should not be null when algorithm is set", sr);
        assertEquals("Algorithm getter should return the value that was set",
                "SHA1PRNG", factory.getAlgorithm());
        assertNull("Provider should still be null", factory.getProvider());
    }

    /**
     * Test that setting a valid provider (first provider on the JVM) without an
     * explicit algorithm uses the default algorithm together with the provider.
     */
    @Test
    public void testCreateSecureRandomWithProviderOnly() throws Exception {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();
        String providerName = getFirstProviderName();
        factory.setProvider(providerName);

        SecureRandom sr = factory.createSecureRandom();

        assertNotNull("SecureRandom should be created with a valid provider", sr);
        assertEquals("Provider getter should return the name that was set",
                providerName, factory.getProvider());
        assertEquals("Algorithm should fall back to the default",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, factory.getAlgorithm());
    }

    /**
     * Test that providing both a valid algorithm and a valid provider creates a
     * SecureRandom instance using both values.
     */
    @Test
    public void testCreateSecureRandomWithAlgorithmAndProvider() throws Exception {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();
        factory.setAlgorithm("SHA1PRNG");
        String providerName = getFirstProviderName();
        factory.setProvider(providerName);

        SecureRandom sr = factory.createSecureRandom();

        assertNotNull("SecureRandom should be created with algorithm and provider", sr);
        assertEquals("Algorithm getter should return the set value", "SHA1PRNG", factory.getAlgorithm());
        assertEquals("Provider getter should return the set value", providerName, factory.getProvider());
    }

    /**
     * Verify that an unknown provider name causes a NoSuchProviderException with
     * an informative message.
     */
    @Test
    public void testCreateSecureRandomWithUnknownProvider() {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();
        factory.setProvider("NON_EXISTENT_PROVIDER");
        factory.setAlgorithm("SHA1PRNG"); // algorithm is valid

        try {
            factory.createSecureRandom();
            fail("Expected NoSuchProviderException to be thrown");
        } catch (NoSuchProviderException ex) {
            assertTrue("Exception message should contain the unknown provider name",
                    ex.getMessage().contains("NON_EXISTENT_PROVIDER"));
        } catch (Exception ex) {
            fail("Expected NoSuchProviderException, but got: " + ex);
        }
    }

    /**
     * Verify that an unknown algorithm name causes a NoSuchAlgorithmException
     * with an informative message.
     */
    @Test
    public void testCreateSecureRandomWithUnknownAlgorithm() {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();
        factory.setAlgorithm("UNKNOWN_ALGO"); // invalid algorithm
        // No provider set – default provider will be used

        try {
            factory.createSecureRandom();
            fail("Expected NoSuchAlgorithmException to be thrown");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue("Exception message should contain the unknown algorithm name",
                    ex.getMessage().contains("UNKNOWN_ALGO"));
        } catch (Exception ex) {
            fail("Expected NoSuchAlgorithmException, but got: " + ex);
        }
    }

    /**
     * Setting the algorithm to {@code null} should make {@link #getAlgorithm()}
     * fall back to the default algorithm.
     */
    @Test
    public void testSetAlgorithmNullFallsBackToDefault() throws Exception {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();
        factory.setAlgorithm(null); // explicit null

        assertEquals("Algorithm should revert to default after setting null",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, factory.getAlgorithm());

        SecureRandom sr = factory.createSecureRandom();
        assertNotNull("SecureRandom should still be creatable after resetting algorithm to null", sr);
    }

    /**
     * Setting the provider to {@code null} should be equivalent to not setting a
     * provider at all.
     */
    @Test
    public void testSetProviderNullBehavesAsNoProvider() throws Exception {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();
        factory.setProvider(null);
        factory.setAlgorithm("SHA1PRNG");

        SecureRandom sr = factory.createSecureRandom();

        assertNotNull("SecureRandom should be created when provider is null", sr);
        assertNull("Provider getter should return null after setting null", factory.getProvider());
        assertEquals("Algorithm getter should return the set value", "SHA1PRNG", factory.getAlgorithm());
    }

    /**
     * Simple getters/setters sanity checks.
     */
    @Test
    public void testGetterSetterConsistency() {
        SecureRandomFactoryBean factory = new SecureRandomFactoryBean();

        // algorithm
        factory.setAlgorithm("SHA1PRNG");
        assertEquals("SHA1PRNG", factory.getAlgorithm());

        // provider
        String providerName = getFirstProviderName();
        factory.setProvider(providerName);
        assertEquals(providerName, factory.getProvider());
    }
}
