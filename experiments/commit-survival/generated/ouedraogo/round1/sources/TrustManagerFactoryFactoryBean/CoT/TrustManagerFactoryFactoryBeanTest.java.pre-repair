package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

/**
 * Test suite for {@link TrustManagerFactoryFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction verification (method signatures are implicit in the test code).</li>
 *   <li>Basic functional behaviour of getters/setters.</li>
 *   <li>Correct handling of default values when algorithm or provider are not set.</li>
 *   <li>Successful creation of a {@link TrustManagerFactory} with default and explicit configuration.</li>
 *   <li>Edge‑case handling: null values, unknown algorithm, unknown provider.</li>
 * </ul>
 */
public class TrustManagerFactoryFactoryBeanTest {

    /**
     * Helper that returns the name of a provider that is guaranteed to support the
     * default TrustManagerFactory algorithm on the current JVM.
     * If no such provider is found the test suite will skip provider‑specific tests.
     */
    private static String findValidProvider() {
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        for (Provider provider : Security.getProviders()) {
            try {
                TrustManagerFactory.getInstance(defaultAlg, provider.getName());
                return provider.getName(); // first provider that works
            } catch (Exception ignored) {
                // continue searching
            }
        }
        return null; // no suitable provider found
    }

    // -------------------------------------------------------------------------
    // 1. Getter / Setter basic behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultAlgorithmWhenNotSet() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expected = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be returned when none is set", expected, bean.getAlgorithm());
    }

    @Test
    public void testSetAndGetAlgorithm() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        assertEquals("Algorithm getter should return the value set via setter", "PKIX", bean.getAlgorithm());
    }

    @Test
    public void testSetAlgorithmToNullFallsBackToDefault() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(null);
        assertEquals("When algorithm is set to null, getter should return default algorithm",
                TrustManagerFactory.getDefaultAlgorithm(),
                bean.getAlgorithm());
    }

    @Test
    public void testProviderGetterSetter() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null by default", bean.getProvider());

        bean.setProvider("SomeProvider");
        assertEquals("Provider getter should return the value set via setter", "SomeProvider", bean.getProvider());
    }

    @Test
    public void testSetProviderToNull() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(null);
        assertNull("Provider getter should return null after setting null", bean.getProvider());
    }

    // -------------------------------------------------------------------------
    // 2. createTrustManagerFactory – normal paths
    // -------------------------------------------------------------------------

    @Test
    public void testCreateTrustManagerFactoryWithDefaults() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // No algorithm or provider set – defaults are used
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created", tmf);
        assertEquals("Factory algorithm should match default",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmf.getAlgorithm());
    }

    @Test
    public void testCreateTrustManagerFactoryWithExplicitAlgorithm() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX"); // PKIX is guaranteed to exist on any standard JDK
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created when algorithm is explicitly set", tmf);
        assertEquals("Factory algorithm should match the explicitly set value", "PKIX", tmf.getAlgorithm());
    }

    @Test
    public void testCreateTrustManagerFactoryWithExplicitProvider() throws Exception {
        String providerName = findValidProvider();
        if (providerName == null) {
            // If we cannot locate a provider we skip this test – it would otherwise fail on exotic JVMs.
            System.out.println("No suitable provider found for provider‑specific test; test skipped.");
            return;
        }

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider(providerName);
        // algorithm left as default
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created with explicit provider", tmf);
        assertEquals("Algorithm should be the default one",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmf.getAlgorithm());
        // Verify that the provider used matches the one we asked for
        assertThat("Provider name should match the one set on the bean",
                tmf.getProvider().getName(),
                is(providerName));
    }

    @Test
    public void testCreateTrustManagerFactoryWithAlgorithmAndProvider() throws Exception {
        String providerName = findValidProvider();
        if (providerName == null) {
            System.out.println("No suitable provider found for algorithm‑and‑provider test; test skipped.");
            return;
        }

        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");
        bean.setProvider(providerName);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created with both algorithm and provider set", tmf);
        assertEquals("Algorithm should match the explicitly set value", "PKIX", tmf.getAlgorithm());
        assertThat("Provider should match the explicitly set value", tmf.getProvider().getName(), is(providerName));
    }

    // -------------------------------------------------------------------------
    // 3. Edge cases – expected exceptions
    // -------------------------------------------------------------------------

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateTrustManagerFactoryWithUnknownAlgorithmThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("THIS_ALGORITHM_DOES_NOT_EXIST");
        bean.createTrustManagerFactory(); // should throw NoSuchAlgorithmException
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateTrustManagerFactoryWithUnknownProviderThrows() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setProvider("THIS_PROVIDER_DOES_NOT_EXIST");
        // Use a valid algorithm so that the failure is due to provider lookup only
        bean.setAlgorithm(TrustManagerFactory.getDefaultAlgorithm());
        bean.createTrustManagerFactory(); // should throw NoSuchProviderException
    }

    @Test
    public void testCreateTrustManagerFactoryWithNullAlgorithmAndProvider() throws Exception {
        // Explicitly set both to null – should behave the same as defaults
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(null);
        bean.setProvider(null);
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        assertNotNull("Factory should be created when both algorithm and provider are null", tmf);
        assertEquals("Algorithm should be default when null", TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm());
        // Provider may be null (default provider) – we just verify that no exception occurs
        assertNotNull("Provider object inside TrustManagerFactory should not be null", tmf.getProvider());
    }

    // -------------------------------------------------------------------------
    // 4. Additional sanity checks (to ensure getters are not accidentally altered)
    // -------------------------------------------------------------------------

    @Test
    public void testMultipleSetCallsOverridePreviousValues() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        bean.setAlgorithm("Alg1");
        bean.setAlgorithm("Alg2");
        assertEquals("Latest algorithm value should win", "Alg2", bean.getAlgorithm());

        bean.setProvider("Prov1");
        bean.setProvider("Prov2");
        assertEquals("Latest provider value should win", "Prov2", bean.getProvider());
    }

    @Test
    public void testCreateTrustManagerFactoryDoesNotCacheInstance() throws Exception {
        // Each call should return a new instance (TrustManagerFactory does not guarantee caching)
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory first = bean.createTrustManagerFactory();
        TrustManagerFactory second = bean.createTrustManagerFactory();

        assertNotSame("Two successive calls should return distinct TrustManagerFactory instances",
                first, second);
    }
}
