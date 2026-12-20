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
 * Unit tests for {@link KeyManagerFactoryFactoryBean}.
 */
public class KeyManagerFactoryFactoryBeanTest {

    /**
     * Verify that {@link KeyManagerFactoryFactoryBean#getAlgorithm()} returns the
     * JDK default algorithm when no algorithm has been set.
     */
    @Test
    public void getAlgorithmReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expected = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should default to JDK default", expected, bean.getAlgorithm());
    }

    /**
     * Verify that a custom algorithm set via {@link #setAlgorithm(String)} is
     * returned by {@link #getAlgorithm()}.
     */
    @Test
    public void setAndGetAlgorithm() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String customAlg = "SunX509"; // commonly supported
        bean.setAlgorithm(customAlg);
        assertEquals("Algorithm should be the one that was set", customAlg, bean.getAlgorithm());
    }

    /**
     * Verify that {@link #getProvider()} returns {@code null} when no provider
     * has been configured.
     */
    @Test
    public void getProviderReturnsNullWhenNotSet() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        assertNull("Provider should be null by default", bean.getProvider());
    }

    /**
     * Verify that a provider name set via {@link #setProvider(String)} is
     * returned by {@link #getProvider()}.
     */
    @Test
    public void setAndGetProvider() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String providerName = "SunJSSE";
        bean.setProvider(providerName);
        assertEquals("Provider should be the one that was set", providerName, bean.getProvider());
    }

    /**
     * Create a {@link KeyManagerFactory} without specifying a provider.
     * The factory should be instantiated using the default provider and the
     * default algorithm.
     */
    @Test
    public void createKeyManagerFactoryWithoutProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // No explicit algorithm or provider – defaults are used
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Factory algorithm should match bean's algorithm",
                bean.getAlgorithm(), kmf.getAlgorithm());
    }

    /**
     * Create a {@link KeyManagerFactory} with a valid provider. The test
     * dynamically discovers a provider that supports the default algorithm to
     * keep the test portable across JDK implementations.
     */
    @Test
    public void createKeyManagerFactoryWithValidProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        String algorithm = bean.getAlgorithm(); // default algorithm
        String provider = findProviderSupportingAlgorithm(algorithm);
        assumeTrue("No provider found that supports algorithm " + algorithm, provider != null);

        bean.setProvider(provider);
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm should match the bean's algorithm", algorithm, kmf.getAlgorithm());

        // Verify that the provider name used by the factory matches the one we set
        assertThat("Provider of the created factory should be the configured one",
                kmf.getProvider().getName(), equalTo(provider));
    }

    /**
     * Attempt to create a {@link KeyManagerFactory} with an invalid algorithm.
     * Expect a {@link NoSuchAlgorithmException}.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void createKeyManagerFactoryWithInvalidAlgorithmThrows() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("ThisAlgorithmDoesNotExist");
        // No provider set, so the default provider will be used – should throw
        bean.createKeyManagerFactory();
    }

    /**
     * Attempt to create a {@link KeyManagerFactory} with an invalid provider.
     * Expect a {@link NoSuchProviderException}.
     */
    @Test(expected = NoSuchProviderException.class)
    public void createKeyManagerFactoryWithInvalidProviderThrows() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setProvider("com.fake.NonExistentProvider");
        // Use a valid algorithm (default) – still should fail because provider is unknown
        bean.createKeyManagerFactory();
    }

    /**
     * Setting the algorithm to {@code null} should revert the bean to use the
     * default algorithm (as verified by {@link #getAlgorithm()}).
     */
    @Test
    public void setAlgorithmToNullResetsToDefault() {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509"); // set a custom value first
        bean.setAlgorithm(null); // reset to null
        assertEquals("Algorithm should fall back to default after setting null",
                KeyManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    /**
     * Setting the provider to {@code null} should reset the provider to {@code null}
     * and subsequent factory creation must use the default provider.
     */
    @Test
    public void setProviderToNullResetsToDefaultProvider() throws Exception {
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // First set a valid provider, then reset to null
        String algorithm = bean.getAlgorithm();
        String provider = findProviderSupportingAlgorithm(algorithm);
        assumeTrue("A suitable provider must exist for this test", provider != null);
        bean.setProvider(provider);
        bean.setProvider(null);

        assertNull("Provider should be null after resetting", bean.getProvider());

        // Creation should succeed using the default provider
        KeyManagerFactory kmf = bean.createKeyManagerFactory();
        assertNotNull("Factory should be created with default provider", kmf);
        assertEquals("Algorithm must match", algorithm, kmf.getAlgorithm());
    }

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    /**
     * Finds the name of a security provider that offers a {@link KeyManagerFactory}
     * service for the specified algorithm. Returns {@code null} if none is found.
     */
    private String findProviderSupportingAlgorithm(String algorithm) {
        for (Provider provider : Security.getProviders()) {
            if (provider.getService("KeyManagerFactory", algorithm) != null) {
                return provider.getName();
            }
        }
        return null;
    }

    /**
     * Simple {@code assumeTrue} implementation that aborts the test when the
     * condition is false. This mirrors JUnit's {@code Assume.assumeTrue} without
     * pulling in the additional dependency.
     */
    private void assumeTrue(String message, boolean condition) {
        if (!condition) {
            throw new org.junit.AssumptionViolatedException(message);
        }
    }
}
