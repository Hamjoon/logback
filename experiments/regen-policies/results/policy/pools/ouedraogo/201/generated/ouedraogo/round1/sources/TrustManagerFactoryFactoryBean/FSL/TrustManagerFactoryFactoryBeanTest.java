package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import javax.net.ssl.TrustManagerFactory;

/**
 * Unit tests for {@link TrustManagerFactoryFactoryBean}.
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Verify that the default algorithm is returned when none is configured.
     */
    @Test
    public void testGetAlgorithmReturnsDefaultWhenUnset() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expected = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm", expected, bean.getAlgorithm());
    }

    /**
     * Verify that a configured algorithm is returned unchanged.
     */
    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertEquals("PKIX", bean.getAlgorithm());
    }

    /**
     * Verify that the provider is {@code null} when not set.
     */
    @Test
    public void testGetProviderReturnsNullWhenUnset() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null by default", bean.getProvider());
    }

    /**
     * Verify that a configured provider name is returned unchanged.
     */
    @Test
    public void testSetAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("SunJSSE");
        assertEquals("SunJSSE", bean.getProvider());
    }

    /**
     * Helper that finds a provider that supports the default TrustManagerFactory algorithm.
     * Returns {@code null} if none is found (unlikely on a standard JDK).
     */
    private String findSupportingProvider() {
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        for (Provider provider : Security.getProviders()) {
            try {
                TrustManagerFactory.getInstance(algorithm, provider.getName());
                return provider.getName(); // this provider works
            } catch (Exception ignored) {
                // continue searching
            }
        }
        return null;
    }

    /**
     * Create a TrustManagerFactory using the default configuration (no algorithm/provider set).
     */
    @Test
    public void testCreateTrustManagerFactoryWithDefaults() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should not be null", tmf);
        assertEquals("Algorithm should be the default one",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmf.getAlgorithm());
    }

    /**
     * Create a TrustManagerFactory when only the algorithm is set.
     */
    @Test
    public void testCreateTrustManagerFactoryWithAlgorithmOnly() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should not be null", tmf);
        assertEquals("PKIX", tmf.getAlgorithm());
    }

    /**
     * Create a TrustManagerFactory when only the provider is set.
     * The test picks a provider that is known to support the default algorithm.
     */
    @Test
    public void testCreateTrustManagerFactoryWithProviderOnly() throws Exception {
        String providerName = findSupportingProvider();
        assumeTrue("No suitable provider found on this JVM – test skipped", providerName != null);

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should not be null", tmf);
        assertEquals("Algorithm should be the default one",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmf.getAlgorithm());
    }

    /**
     * Create a TrustManagerFactory when both algorithm and provider are set.
     */
    @Test
    public void testCreateTrustManagerFactoryWithAlgorithmAndProvider() throws Exception {
        String providerName = findSupportingProvider();
        assumeTrue("No suitable provider found on this JVM – test skipped", providerName != null);

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        bean.setProvider(providerName);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should not be null", tmf);
        assertEquals("PKIX", tmf.getAlgorithm());
    }

    /**
     * Verify that an unknown algorithm results in NoSuchAlgorithmException.
     */
    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithUnknownAlgorithm() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        bean.createTrustManagerFactory(); // should throw
    }

    /**
     * Verify that an unknown provider results in NoSuchProviderException.
     */
    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactoryWithUnknownProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        bean.createTrustManagerFactory(); // should throw
    }

    /**
     * JUnit's assumeTrue helper – reimplemented here to avoid additional imports.
     */
    private static void assumeTrue(String message, boolean condition) {
        if (!condition) {
            org.junit.Assume.assumeTrue(message, false);
        }
    }
}
