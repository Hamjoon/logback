package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

/**
 * Comprehensive JUnit 4 test suite for {@link KeyManagerFactoryFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default algorithm handling.</li>
 *   <li>Setting and retrieving algorithm and provider values.</li>
 *   <li>Successful creation of {@link KeyManagerFactory} with/without a provider.</li>
 *   <li>Correct exception propagation for unknown algorithms or providers.</li>
 *   <li>Behaviour when the provider is reset to {@code null}.</li>
 * </ul>
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * Verify that when no algorithm is configured, the bean returns the JDK default.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenUnset() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be returned when none is set",
                expected, bean.getAlgorithm());
    }

    /**
     * Verify that a configured algorithm is returned unchanged.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String customAlg = "SunX509"; // widely available in standard JDKs
        bean.setAlgorithm(customAlg);
        assertEquals("Algorithm getter should return the value set via setter",
                customAlg, bean.getAlgorithm());
    }

    /**
     * Verify that a configured provider is returned unchanged.
     */
    @Test
    public void testSetAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String providerName = "SunJSSE";
        bean.setProvider(providerName);
        assertEquals("Provider getter should return the value set via setter",
                providerName, bean.getProvider());
    }

    /**
     * Create a {@link KeyManagerFactory} with default configuration (no algorithm,
     * no provider). The resulting factory must be non‑null and must use the default
     * algorithm.
     */
    @Test
    public void testCreateFactoryWithDefaults() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created with default configuration", kmf);
        assertEquals("Factory algorithm must match bean's algorithm",
                bean.getAlgorithm(), kmf.getAlgorithm());
    }

    /**
     * Create a factory using a custom algorithm but no explicit provider.
     */
    @Test
    public void testCreateFactoryWithCustomAlgorithmNoProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // Use a known algorithm that is present on all JDKs.
        String customAlg = "SunX509";
        bean.setAlgorithm(customAlg);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created with custom algorithm", kmf);
        assertEquals("Factory algorithm must match the custom algorithm",
                customAlg, kmf.getAlgorithm());
        // Provider should be the default provider (i.e., not null)
        assertNotNull("Factory provider should be resolved (default provider)", kmf.getProvider());
    }

    /**
     * Create a factory using both a custom algorithm and a known provider.
     */
    @Test
    public void testCreateFactoryWithCustomAlgorithmAndProvider() throws Exception {
        // Verify that the test environment actually has the provider we intend to use.
        String providerName = "SunJSSE";
        Provider provider = Security.getProvider(providerName);
        assumeTrue("Test requires provider " + providerName + " to be present", provider != null);

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");
        bean.setProvider(providerName);

        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("Factory should be created when both algorithm and provider are valid", kmf);
        assertEquals("Algorithm must match the configured one", "SunX509", kmf.getAlgorithm());
        assertEquals("Provider name must match the configured one",
                providerName, kmf.getProvider().getName());
    }

    /**
     * Verify that an unknown provider name results in {@link NoSuchProviderException}.
     */
    @Test
    public void testCreateFactoryWithUnknownProviderThrows() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("nonexistent-provider-xyz");

        // Use the default algorithm to isolate the provider error.
        bean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());

        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchProviderException for an unknown provider");
        } catch (NoSuchProviderException e) {
            // Expected path
            assertThat(e.getMessage(), containsString("nonexistent-provider-xyz"));
        } catch (Exception e) {
            fail("Expected NoSuchProviderException, but got: " + e);
        }
    }

    /**
     * Verify that an unknown algorithm name results in {@link NoSuchAlgorithmException}.
     */
    @Test
    public void testCreateFactoryWithUnknownAlgorithmThrows() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("nonexistent-algorithm-xyz");

        // No provider set – rely on default provider.
        try {
            bean.createKeyManagerFactory();
            fail("Expected NoSuchAlgorithmException for an unknown algorithm");
        } catch (NoSuchAlgorithmException e) {
            // Expected path
            assertThat(e.getMessage(), containsString("nonexistent-algorithm-xyz"));
        } catch (Exception e) {
            fail("Expected NoSuchAlgorithmException, but got: " + e);
        }
    }

    /**
     * Ensure that setting the provider to {@code null} after having set a valid
     * provider resets the bean to use the default provider.
     */
    @Test
    public void testResetProviderToNullFallsBackToDefault() throws Exception {
        String providerName = "SunJSSE";
        Provider provider = Security.getProvider(providerName);
        assumeTrue("Test requires provider " + providerName + " to be present", provider != null);

        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        // Reset to null
        bean.setProvider(null);

        // Use a known algorithm to avoid algorithm‑related failures.
        bean.setAlgorithm("SunX509");

        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("Factory should be created after resetting provider to null", kmf);
        // The provider returned by the factory should no longer be the explicitly set one.
        assertNotEquals("Factory provider should not be the previously set provider after reset",
                providerName, kmf.getProvider().getName());
    }

    /**
     * Helper that mimics JUnit's Assume.assumeTrue without pulling in the whole
     * JUnit assumptions API (kept lightweight for this test suite).
     */
    private static void assumeTrue(String message, boolean condition) {
        if (!condition) {
            System.out.println("ASSUMPTION FAILED: " + message + " – test will be skipped.");
            org.junit.Assume.assumeTrue(message, false);
        }
    }
}
