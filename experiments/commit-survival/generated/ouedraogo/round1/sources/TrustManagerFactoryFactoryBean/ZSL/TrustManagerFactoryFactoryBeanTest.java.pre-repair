package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

/**
 * Unit tests for {@link TrustManagerFactoryFactoryBean}.
 *
 * These tests cover:
 * <ul>
 *   <li>Default algorithm handling</li>
 *   <li>Custom algorithm and provider configuration</li>
 *   <li>Creation of {@link TrustManagerFactory} instances with and without a provider</li>
 *   <li>Proper exception propagation for unknown algorithms or providers</li>
 * </ul>
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Helper to obtain a known provider name that supports TrustManagerFactory.
     * Most JDKs ship with the "SunJSSE" provider; if it is unavailable we fallback
     * to the first provider that offers a TrustManagerFactory service.
     */
    private static String findUsableProvider() {
        // Prefer the well‑known SunJSSE provider if present.
        Provider sunJsse = Security.getProvider("SunJSSE");
        if (sunJsse != null) {
            return sunJsse.getName();
        }
        // Otherwise iterate over all providers and return the first that
        // provides the TrustManagerFactory service.
        for (Provider p : Security.getProviders()) {
            if (p.getService("TrustManagerFactory", TrustManagerFactory.getDefaultAlgorithm()) != null) {
                return p.getName();
            }
        }
        // If no provider is found, the environment is unexpected; return null.
        return null;
    }

    @Test
    public void testGetAlgorithmReturnsDefaultWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should default to TrustManagerFactory's default", defaultAlg, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String customAlg = "PKIX"; // PKIX is the typical default, but using explicitly is fine
        bean.setAlgorithm(customAlg);
        assertEquals("Algorithm getter should return the value set via setter", customAlg, bean.getAlgorithm());
    }

    @Test
    public void testGetProviderWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null when not set", bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String provider = "DummyProvider";
        bean.setProvider(provider);
        assertEquals("Provider getter should return the value set via setter", provider, bean.getProvider());
    }

    @Test
    public void testCreateTrustManagerFactoryWithoutProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // Use default algorithm (no explicit set)
        TrustManagerFactory tmf = bean.createTrustManagerFactory();
        assertNotNull("Factory should be created", tmf);
        // Verify that the algorithm used matches the bean's algorithm
        assertThat(tmf.getAlgorithm(), is(bean.getAlgorithm()));
        // Provider may be default; ensure it's non‑null
        assertNotNull("Provider of the created factory should not be null", tmf.getProvider());
    }

    @Test
    public void testCreateTrustManagerFactoryWithValidProvider() throws Exception {
        String providerName = findUsableProvider();
        assumeTrue("A usable JSSE provider must be available for this test", providerName != null);

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        // Use default algorithm; the provider must support it
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created with a valid provider", tmf);
        assertEquals("Provider name on the created factory must match the configured one",
                providerName, tmf.getProvider().getName());
        assertThat(tmf.getAlgorithm(), is(bean.getAlgorithm()));
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactoryWithInvalidProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("non.existent.provider");
        // The algorithm defaults to a valid value, but the provider does not exist,
        // so a NoSuchProviderException must be thrown.
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithInvalidAlgorithm() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("nonexistent-algorithm");
        // No provider is set, therefore the default provider is used,
        // which cannot find the bogus algorithm.
        bean.createTrustManagerFactory();
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithInvalidAlgorithmAndValidProvider() throws Exception {
        String providerName = findUsableProvider();
        assumeTrue("A usable JSSE provider must be available for this test", providerName != null);

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        bean.setAlgorithm("nonexistent-algorithm");
        // Provider exists but does not recognise the bogus algorithm.
        bean.createTrustManagerFactory();
    }

    /**
     * Helper that mirrors JUnit's Assume.assumeTrue without pulling in the full
     * org.junit.Assume class (which is allowed, but keeping the test self‑contained).
     */
    private static void assumeTrue(String message, boolean condition) {
        if (!condition) {
            // JUnit 4 treats an AssumptionViolatedException as a skipped test.
            throw new org.junit.AssumptionViolatedException(message);
        }
    }
}
