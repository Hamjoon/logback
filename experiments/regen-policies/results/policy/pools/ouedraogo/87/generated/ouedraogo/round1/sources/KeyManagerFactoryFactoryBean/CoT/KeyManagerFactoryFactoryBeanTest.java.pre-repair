package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import javax.net.ssl.KeyManagerFactory;

/**
 * JUnit 4 test cases for {@link KeyManagerFactoryFactoryBean}.
 *
 * The test suite covers:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal operation (default and custom configuration)</li>
 *   <li>Edge‑case handling (null values, unknown algorithms/providers)</li>
 *   <li>Exception propagation from {@link KeyManagerFactory#getInstance(String)} and
 *       {@link KeyManagerFactory#getInstance(String, String)}</li>
 * </ul>
 */
public class KeyManagerFactoryFactoryBeanTest {

    /* -------------------------------------------------------------
     *  Public methods of KeyManagerFactoryFactoryBean (extracted)
     * -------------------------------------------------------------
     *
     * public KeyManagerFactory createKeyManagerFactory()
     *        throws NoSuchProviderException, NoSuchAlgorithmException
     *
     * public String getAlgorithm()
     *
     * public void setAlgorithm(String algorithm)
     *
     * public String getProvider()
     *
     * public void setProvider(String provider)
     *
     * ------------------------------------------------------------- */

    /**
     * Verify that {@link #getAlgorithm()} returns the JDK default algorithm
     * when no algorithm has been configured.
     */
    @Test
    public void testGetAlgorithmDefault() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be returned when none is set", expected, bean.getAlgorithm());
    }

    /**
     * Verify that a configured algorithm is returned unchanged.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algo = "SunX509"; // typical default, but any non‑null string is acceptable for the getter test
        bean.setAlgorithm(algo);
        assertEquals("Algorithm getter should return the value set via setter", algo, bean.getAlgorithm());
    }

    /**
     * Setting the algorithm to {@code null} should cause the getter to fall back
     * to the default algorithm.
     */
    @Test
    public void testSetAlgorithmNullRevertsToDefault() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(null);
        assertEquals("Null algorithm should revert to default", KeyManagerFactory.getDefaultAlgorithm(), bean.getAlgorithm());
    }

    /**
     * Verify default provider handling (no provider configured → getter returns null).
     */
    @Test
    public void testGetProviderDefault() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull("Provider should be null when not set", bean.getProvider());
    }

    /**
     * Verify that a configured provider name is returned unchanged.
     */
    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String provider = "SunJSSE";
        bean.setProvider(provider);
        assertEquals("Provider getter should return the value set via setter", provider, bean.getProvider());
    }

    /**
     * Setting the provider to {@code null} should result in a null return from the getter.
     */
    @Test
    public void testSetProviderNull() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", bean.getProvider());
    }

    /**
     * Create a {@link KeyManagerFactory} using the bean's default configuration.
     * Expected to succeed and return a non‑null factory.
     */
    @Test
    public void testCreateKeyManagerFactoryWithDefaultSettings()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory created with default settings must not be null", kmf);
        assertEquals("Algorithm of created factory must match default algorithm",
                KeyManagerFactory.getDefaultAlgorithm(), kmf.getAlgorithm());
    }

    /**
     * Create a {@link KeyManagerFactory} after explicitly setting a known algorithm.
     * The provider is left as {@code null} (default provider).
     */
    @Test
    public void testCreateKeyManagerFactoryWithCustomAlgorithm()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algo = KeyManagerFactory.getDefaultAlgorithm(); // guaranteed to exist
        bean.setAlgorithm(algo);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created when a valid algorithm is set", kmf);
        assertEquals("Factory algorithm must match the one set on the bean", algo, kmf.getAlgorithm());
    }

    /**
     * Create a {@link KeyManagerFactory} with both a valid algorithm and a valid provider.
     * The test picks the first available provider from {@link Security#getProviders()}.
     */
    @Test
    public void testCreateKeyManagerFactoryWithCustomAlgorithmAndProvider()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        // Find a provider that actually supports KeyManagerFactory for the default algorithm
        Provider chosenProvider = null;
        String algo = KeyManagerFactory.getDefaultAlgorithm();
        for (Provider p : Security.getProviders()) {
            try {
                // Try to obtain an instance – if it works, the provider is suitable
                KeyManagerFactory.getInstance(algo, p.getName());
                chosenProvider = p;
                break;
            } catch (Exception ignored) {
                // continue searching
            }
        }
        // If no provider could be found (unlikely on a standard JDK), skip the test.
        assumeTrue("No suitable provider found for algorithm " + algo, chosenProvider != null);

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(algo);
        bean.setProvider(chosenProvider.getName());

        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created with valid algorithm and provider", kmf);
        assertEquals("Factory algorithm must match the one set on the bean", algo, kmf.getAlgorithm());
    }

    /**
     * Supplying an unknown algorithm must result in {@link NoSuchAlgorithmException}.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateKeyManagerFactoryWithInvalidAlgorithmThrows()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST_12345");
        // Provider left null so the default provider is used.
        bean.createKeyManagerFactory(); // should throw
    }

    /**
     * Supplying an unknown provider must result in {@link NoSuchProviderException}.
     */
    @Test(expected = NoSuchProviderException.class)
    public void testCreateKeyManagerFactoryWithInvalidProviderThrows()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST_12345");
        bean.createKeyManagerFactory(); // should throw
    }

    // -----------------------------------------------------------------
    // Helper method to make JUnit assume a condition; if false, the test is ignored.
    // -----------------------------------------------------------------
    private static void assumeTrue(String message, boolean condition) {
        if (!condition) {
            org.junit.Assume.assumeTrue(message, false);
        }
    }
}
