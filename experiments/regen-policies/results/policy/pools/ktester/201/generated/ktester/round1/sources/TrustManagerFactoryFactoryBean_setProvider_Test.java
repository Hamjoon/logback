package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.NoSuchAlgorithmException;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_setProvider_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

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
        assertEquals(providerName, tmf.getProvider().getName(), "Created TrustManagerFactory should use the requested provider.");
    }
}
