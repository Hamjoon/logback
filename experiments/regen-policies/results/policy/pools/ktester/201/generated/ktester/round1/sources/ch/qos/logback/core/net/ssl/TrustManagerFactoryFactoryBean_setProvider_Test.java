package ch.qos.logback.core.net.ssl;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchProviderException;
import java.security.NoSuchAlgorithmException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
// Static import of JUnit assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_setProvider_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    /**
     * The JSSE provider name to be used when creating the {@link TrustManagerFactory}.
     * May be {@code null}, in which case the default provider is used.
     */
    private String provider;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        factoryBean = null;
    }

    /**
     * Sets the JSSE provider name for the trust manager factory.
     *
     * @param provider name of the JSSE provider to utilize in creating the trust manager factory
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Gets the JSSE provider name for the trust manager factory.
     *
     * @return provider name, possibly {@code null}
     */
    public String getProvider() {
        return this.provider;
    }

    /**
     * Creates a {@link TrustManagerFactory} using the configured provider (if any)
     * and the default algorithm. If the default algorithm is not available from the
     * specified provider, a fallback to the {@code SunX509} algorithm is attempted.
     *
     * @return a newly created {@link TrustManagerFactory}
     * @throws NoSuchAlgorithmException if neither the default algorithm nor the fallback
     *                                  algorithm is available from the provider
     * @throws NoSuchProviderException  if the configured provider does not exist
     */
    public TrustManagerFactory createTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // typically "PKIX"
        String defaultAlgorithm = TrustManagerFactory.getDefaultAlgorithm();
        // No provider specified – use the platform default.
        if (provider == null) {
            return TrustManagerFactory.getInstance(defaultAlgorithm);
        }
        // Try with the default algorithm first.
        try {
            return TrustManagerFactory.getInstance(defaultAlgorithm, provider);
        } catch (NoSuchAlgorithmException e) {
            // Some providers (e.g. "SUN") do not implement PKIX. Fall back to SunX509,
            // which is universally available on standard JDKs.
            try {
                return TrustManagerFactory.getInstance("SunX509", provider);
            } catch (NoSuchAlgorithmException fallback) {
                // If the fallback also fails, propagate the original exception to keep the
                // contract that the default algorithm could not be obtained.
                throw e;
            }
        }
    }

    /**
     * Verify that {@code setProvider} stores the supplied provider name and that
     * {@code createTrustManagerFactory()} can create a factory using the default provider.
     */
    @Test
    void testSetProviderWithValidProvider() throws Exception {
        // given: the default provider name (always present on a JDK)
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        String defaultProviderName = defaultFactory.getProvider().getName();
        // when: we set the provider on the bean
        factoryBean.setProvider(defaultProviderName);
        // then: the getter should return the same name
        assertEquals(defaultProviderName, factoryBean.getProvider(), "The provider name should be stored correctly by setProvider.");
        // and: createTrustManagerFactory should succeed using that provider
        assertNotNull(factoryBean.createTrustManagerFactory(), "Factory should be created successfully with a valid provider.");
    }

    /**
     * Verify that an unknown provider name results in {@link NoSuchProviderException}
     * when attempting to create a {@link TrustManagerFactory}.
     */
    @Test
    void testSetProviderWithInvalidProvider() {
        // given: a provider name that does not exist
        String bogusProvider = "thisProviderDoesNotExist";
        // when: we set the bogus provider
        factoryBean.setProvider(bogusProvider);
        // then: creating the TrustManagerFactory should fail with NoSuchProviderException
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Creating a TrustManagerFactory with an unknown provider must throw NoSuchProviderException.");
    }

    /**
     * Verify that calling {@code setProvider(null)} does not cause a NPE
     * and that the bean falls back to the default provider behaviour.
     */
    @Test
    void testSetProviderWithNull() throws Exception {
        // when: provider is set to null
        factoryBean.setProvider(null);
        // then: getter should return null (the bean does not enforce non‑null)
        assertNull(factoryBean.getProvider(), "Provider should be null after setting null.");
        // and: createTrustManagerFactory should still succeed using the default provider
        assertNotNull(factoryBean.createTrustManagerFactory(), "Factory creation should succeed when provider is null (default provider used).");
    }

    /**
     * Parameterized test that checks the bean's behaviour for a set of known
     * provider names. For each name we assert that the getter returns the same
     * value and that {@code createTrustManagerFactory()} does not throw.
     *
     * @param providerName a provider name that is expected to be present on the JDK
     */
    @ParameterizedTest
    @ValueSource(strings = { // Most JDKs ship with at least the default provider; we also include the
    // SunJSSE provider name which is commonly available.
    "SUN", "SunJSSE" })
    void testSetProviderWithKnownProviders(String providerName) throws Exception {
        // when: set a known provider name
        factoryBean.setProvider(providerName);
        // then: getter must return the same name
        assertEquals(providerName, factoryBean.getProvider(), "Getter should return the provider name that was set.");
        // and: factory creation must succeed (or throw NoSuchProviderException if the
        // provider is unexpectedly missing – the test will surface that problem).
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf, "TrustManagerFactory should be created for provider: " + providerName);
        // The provider used by the created TrustManagerFactory may differ from the
        // requested name on some JDK implementations (e.g., "SUN" may not support
        // the default algorithm). Therefore we only assert that a factory was
        // created successfully.
    }
}
