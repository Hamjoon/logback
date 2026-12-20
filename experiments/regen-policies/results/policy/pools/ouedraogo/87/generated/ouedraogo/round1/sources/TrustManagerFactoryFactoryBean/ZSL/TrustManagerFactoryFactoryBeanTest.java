package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

/**
 * Unit tests for {@link TrustManagerFactoryFactoryBean}.
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Helper that returns a provider name that is guaranteed to support
     * {@link TrustManagerFactory}. If none is found the test that depends on it
     * will be skipped.
     */
    private static String findSupportedProvider() {
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        for (Provider provider : Security.getProviders()) {
            try {
                // If this call succeeds the provider supports TrustManagerFactory for the algorithm
                TrustManagerFactory.getInstance(defaultAlg, provider.getName());
                return provider.getName();
            } catch (Exception ignored) {
                // continue searching
            }
        }
        return null; // no suitable provider found
    }

    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String customAlg = "PKIX"; // most JDKs support PKIX
        bean.setAlgorithm(customAlg);
        assertEquals(customAlg, bean.getAlgorithm());
    }

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull(bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String providerName = findSupportedProvider();
        Assume.assumeTrue("A suitable TrustManagerFactory provider is required for this test", providerName != null);
        bean.setProvider(providerName);
        assertEquals(providerName, bean.getProvider());
    }

    @Test
    public void testCreateTrustManagerFactoryWithDefaultSettings() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        // The created factory must use the default algorithm
        assertEquals(bean.getAlgorithm(), tmf.getAlgorithm());
        // No provider was specified, so the provider name can be any default; we only assert it's non‑null
        assertNotNull(tmf.getProvider());
    }

    @Test
    public void testCreateTrustManagerFactoryWithCustomAlgorithm() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // Use the default algorithm explicitly – it is guaranteed to exist
        String alg = TrustManagerFactory.getDefaultAlgorithm();
        bean.setAlgorithm(alg);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(alg, tmf.getAlgorithm());
    }

    @Test
    public void testCreateTrustManagerFactoryWithProvider() throws Exception {
        String providerName = findSupportedProvider();
        Assume.assumeTrue("A suitable TrustManagerFactory provider is required for this test", providerName != null);

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        // Use default algorithm to keep the test simple
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());

        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(bean.getAlgorithm(), tmf.getAlgorithm());
        assertEquals(providerName, tmf.getProvider().getName());
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithInvalidAlgorithmThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        // No provider set – the default provider will be consulted and should fail
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactoryWithInvalidProviderThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("NON_EXISTENT_PROVIDER_12345");
        // Use a valid algorithm to isolate the provider error
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        bean.createTrustManagerFactory();
    }
}
