package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class SecureRandomFactoryBean_createSecureRandom_Test {

    /**
     * Instance under test.
     */
    private SecureRandomFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean for each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray state remains between tests.
        factoryBean = null;
    }

    /**
     * Verify that the factory creates a {@link SecureRandom} instance when
     * no algorithm or provider is configured (defaults are used).
     */
    @Test
    void testDefaults() throws Exception {
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr, "SecureRandom should be created with default settings");
    }

    /**
     * Verify that an explicit, valid provider can be supplied and the
     * factory still returns a usable {@link SecureRandom} instance.
     */
    @Test
    void testExplicitProvider() throws Exception {
        // Obtain a known provider name from the default algorithm.
        SecureRandom reference = SecureRandom.getInstance(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM);
        String providerName = reference.getProvider().getName();
        factoryBean.setProvider(providerName);
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr, "SecureRandom should be created with explicit provider");
        assertEquals(providerName, sr.getProvider().getName(), "The created SecureRandom should use the provider that was set");
    }

    /**
     * Verify that an unknown provider name results in a {@link NoSuchProviderException}
     * whose message contains the supplied provider name.
     */
    @Test
    void testUnknownProvider() {
        // Use a deliberately bogus provider name.
        String fakeProviderName = "FAKE_PROVIDER";
        factoryBean.setProvider(fakeProviderName);
        NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Expected NoSuchProviderException for an unknown provider");
        assertTrue(ex.getMessage().contains(fakeProviderName), "Exception message should contain the unknown provider name");
    }

    /**
     * Verify that an unknown algorithm name results in a {@link NoSuchAlgorithmException}
     * whose message contains the supplied algorithm name.
     */
    @Test
    void testUnknownAlgorithm() {
        // Use a deliberately bogus algorithm name.
        String fakeAlgorithmName = "FAKE_ALGORITHM";
        factoryBean.setAlgorithm(fakeAlgorithmName);
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Expected NoSuchAlgorithmException for an unknown algorithm");
        assertTrue(ex.getMessage().contains(fakeAlgorithmName), "Exception message should contain the unknown algorithm name");
    }

    /**
     * JSON test case group {@code createSecureRandom_validAlgorithm_noProvider}.
     * <p>
     * For each supplied algorithm the factory must call
     * {@code SecureRandom.getInstance(String)} and return a non‑null instance.
     * The provider is intentionally left {@code null} to exercise the
     * no‑provider branch of {@code createSecureRandom()}.
     *
     * @param algorithm a known secure‑random algorithm (e.g. {@code SHA1PRNG})
     */
    @ParameterizedTest(name = "valid algorithm without provider: {0}")
    @CsvSource({ // Add more algorithms here if desired.
    "SHA1PRNG" })
    void testValidAlgorithmNoProvider(String algorithm) throws Exception {
        // Arrange: set only the algorithm, keep provider null.
        factoryBean.setAlgorithm(algorithm);
        // explicit null for clarity.
        factoryBean.setProvider(null);
        // Act: create the SecureRandom instance.
        SecureRandom sr = factoryBean.createSecureRandom();
        // Assert: instance is non‑null and uses the requested algorithm.
        assertNotNull(sr, "SecureRandom should not be null for algorithm " + algorithm);
        assertEquals(algorithm, sr.getAlgorithm(), "SecureRandom should be created with the specified algorithm");
    }
}
