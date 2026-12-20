package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import javax.net.ssl.KeyManagerFactory;

/**
 * JUnit 4 test suite for {@link KeyManagerFactoryFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public accessor/mutator methods.</li>
 *   <li>Normal creation of {@link KeyManagerFactory} with default and custom settings.</li>
 *   <li>Edge‑case handling such as null values, unknown algorithms and unknown providers.</li>
 * </ul>
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * Verify that, when no algorithm is set, {@link KeyManagerFactoryFactoryBean#getAlgorithm()}
     * returns the JRE default algorithm.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should default to JRE default", expected, bean.getAlgorithm());
    }

    /**
     * Verify that a explicitly set algorithm is returned unchanged.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algo = "SunX509";               // a commonly available algorithm
        bean.setAlgorithm(algo);
        assertEquals("Algorithm getter should return the value set via setter", algo, bean.getAlgorithm());
    }

    /**
     * Setting a {@code null} algorithm should make the bean fall back to the default algorithm.
     */
    @Test
    public void testSetAlgorithmNullRevertsToDefault() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(null);
        assertEquals("Null algorithm should revert to default",
                KeyManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    /**
     * Verify that {@link #getProvider()} returns the value set via {@link #setProvider(String)}.
     */
    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String provider = "SUN";
        bean.setProvider(provider);
        assertEquals("Provider getter should return the value set via setter", provider, bean.getProvider());
    }

    /**
     * Setting a {@code null} provider should be reflected by the getter.
     */
    @Test
    public void testSetProviderNull() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", bean.getProvider());
    }

    /**
     * Create a {@link KeyManagerFactory} using the bean's default configuration
     * (no algorithm or provider set). The returned instance must be non‑null and
     * use the default algorithm.
     */
    @Test
    public void testCreateKeyManagerFactoryWithDefaults() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should not be null with default configuration", kmf);
        assertEquals("Factory algorithm should be the default algorithm",
                KeyManagerFactory.getDefaultAlgorithm(),
                kmf.getAlgorithm());
    }

    /**
     * Create a {@link KeyManagerFactory} after explicitly setting a known algorithm.
     * The factory should be created successfully.
     */
    @Test
    public void testCreateKeyManagerFactoryWithCustomAlgorithm() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // Use the default algorithm name – it is guaranteed to exist.
        String algo = KeyManagerFactory.getDefaultAlgorithm();
        bean.setAlgorithm(algo);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created with a valid custom algorithm", kmf);
        assertEquals("Factory algorithm should match the one set on the bean", algo, kmf.getAlgorithm());
    }

    /**
     * Supplying an unknown algorithm name must result in {@link NoSuchAlgorithmException}.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateKeyManagerFactoryWithUnknownAlgorithm() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("completely.fake.Algo");
        bean.createKeyManagerFactory(); // should throw
    }

    /**
     * Supplying an unknown provider name must result in {@link NoSuchProviderException}.
     */
    @Test(expected = NoSuchProviderException.class)
    public void testCreateKeyManagerFactoryWithUnknownProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("non.existent.provider");
        // Use a known algorithm to isolate the provider error
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        bean.createKeyManagerFactory(); // should throw
    }

    /**
     * Find a real provider that supports the default algorithm and verify that the bean
     * can create a {@link KeyManagerFactory} when that provider is specified.
     */
    @Test
    public void testCreateKeyManagerFactoryWithValidProvider() throws Exception {
        String defaultAlgo = KeyManagerFactory.getDefaultAlgorithm();
        String validProvider = null;

        // Scan installed providers for one that can instantiate the factory with the default algorithm.
        for (Provider p : Security.getProviders()) {
            try {
                KeyManagerFactory.getInstance(defaultAlgo, p.getName());
                validProvider = p.getName();
                break; // first matching provider is sufficient
            } catch (Exception ignored) {
                // continue searching
            }
        }

        // If no provider is found (highly unlikely on a standard JRE) we skip the test.
        assumeTrue("No provider supports the default algorithm; cannot perform provider‑specific test", validProvider != null);

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(validProvider);
        // No explicit algorithm – bean will use the default one.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("Factory should be created with a valid provider", kmf);
        assertEquals("Factory algorithm should be the default algorithm",
                defaultAlgo,
                kmf.getAlgorithm());
    }

    /**
     * Helper to make assumptions in JUnit 4 (available via {@code org.junit.Assume}).
     */
    private static void assumeTrue(String message, boolean condition) {
        org.junit.Assume.assumeTrue(message, condition);
    }
}
