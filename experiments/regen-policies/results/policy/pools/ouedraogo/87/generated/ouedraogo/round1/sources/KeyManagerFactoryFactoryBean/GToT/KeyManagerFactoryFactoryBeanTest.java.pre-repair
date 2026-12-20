package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

/**
 * Comprehensive JUnit‑4 test suite for {@link KeyManagerFactoryFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic getters / setters</li>
 *   <li>default values when nothing is configured</li>
 *   <li>successful creation of {@link KeyManagerFactory} with various
 *       combinations of algorithm / provider</li>
 *   <li>error handling for unknown algorithms and providers</li>
 * </ul>
 */
public class KeyManagerFactoryFactoryBeanTest {

    // -----------------------------------------------------------------------
    // Helper utilities
    // -----------------------------------------------------------------------

    /**
     * Returns the name of a provider that is guaranteed to exist on the current
     * JVM. If no provider can be found (highly unlikely), the test that depends
     * on a provider is skipped.
     */
    private static String getExistingProviderName() {
        Provider[] providers = Security.getProviders();
        return (providers != null && providers.length > 0) ? providers[0].getName() : null;
    }

    // -----------------------------------------------------------------------
    // 1. getAlgorithm() – default handling
    // -----------------------------------------------------------------------

    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("When no algorithm is set, getAlgorithm() should return the default algorithm",
                expected, bean.getAlgorithm());
    }

    // -----------------------------------------------------------------------
    // 2. setAlgorithm() / getAlgorithm()
    // -----------------------------------------------------------------------

    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algo = KeyManagerFactory.getDefaultAlgorithm(); // guaranteed to be valid
        bean.setAlgorithm(algo);
        assertEquals("After setting, getAlgorithm() should return the same value", algo, bean.getAlgorithm());
    }

    // -----------------------------------------------------------------------
    // 3. getProvider() / setProvider()
    // -----------------------------------------------------------------------

    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String provider = "someProvider";
        bean.setProvider(provider);
        assertEquals("Provider getter should return the value set via setter", provider, bean.getProvider());
    }

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull("Provider should be null when not configured", bean.getProvider());
    }

    // -----------------------------------------------------------------------
    // 4. createKeyManagerFactory() – happy paths
    // -----------------------------------------------------------------------

    @Test
    public void testCreateFactoryWithDefaults() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created with default algorithm/provider", kmf);
    }

    @Test
    public void testCreateFactoryWithCustomAlgorithmOnly() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algo = KeyManagerFactory.getDefaultAlgorithm(); // valid algorithm
        bean.setAlgorithm(algo);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created when only a valid algorithm is set", kmf);
    }

    @Test
    public void testCreateFactoryWithCustomProviderOnly() throws Exception {
        String providerName = getExistingProviderName();
        if (providerName == null) {
            // No provider available – skip test (cannot happen on a standard JRE)
            return;
        }
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created when only a valid provider is set", kmf);
    }

    @Test
    public void testCreateFactoryWithCustomAlgorithmAndProvider() throws Exception {
        String providerName = getExistingProviderName();
        if (providerName == null) {
            return;
        }
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algo = KeyManagerFactory.getDefaultAlgorithm(); // valid algorithm
        bean.setAlgorithm(algo);
        bean.setProvider(providerName);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created when both algorithm and provider are valid", kmf);
    }

    // -----------------------------------------------------------------------
    // 5. createKeyManagerFactory() – error handling (invalid provider / algorithm)
    // -----------------------------------------------------------------------

    @Test
    public void testCreateFactoryWithInvalidProviderThrowsNoSuchProviderException() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("com.example.NonExistentProvider");
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchProviderException for an unknown provider");
        } catch (NoSuchProviderException e) {
            // expected
        } catch (NoSuchAlgorithmException e) {
            fail("Expected NoSuchProviderException, but got NoSuchAlgorithmException");
        }
    }

    @Test
    public void testCreateFactoryWithInvalidAlgorithmThrowsNoSuchAlgorithmException() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("non.existent.Algorithm");
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // expected
        } catch (NoSuchProviderException e) {
            fail("Expected NoSuchAlgorithmException, but got NoSuchProviderException");
        }
    }

    @Test
    public void testCreateFactoryWithInvalidAlgorithmAndValidProviderThrowsNoSuchAlgorithmException() {
        String providerName = getExistingProviderName();
        if (providerName == null) {
            return;
        }
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        bean.setAlgorithm("non.existent.Algorithm");
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchAlgorithmException when algorithm is unknown even if provider is valid");
        } catch (NoSuchAlgorithmException e) {
            // expected
        } catch (NoSuchProviderException e) {
            fail("Expected NoSuchAlgorithmException, but got NoSuchProviderException");
        }
    }
}
