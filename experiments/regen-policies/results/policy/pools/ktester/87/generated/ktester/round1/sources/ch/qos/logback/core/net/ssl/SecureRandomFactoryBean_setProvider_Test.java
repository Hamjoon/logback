package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SecureRandomFactoryBean_setProvider_Test {

    private SecureRandomFactoryBean factoryBean;

    /**
     * A fake provider name used for negative test cases.
     */
    private static final String FAKE_PROVIDER_NAME = "FAKE_PROVIDER";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no leftover state interferes with other tests
        factoryBean = null;
    }

    /**
     * Supplies the data for {@link #setProviderStoresVariousValues(String, String)}.
     *
     * @return a stream of arguments: (input provider, expected provider)
     */
    private static Stream<Arguments> providerValues() {
        return Stream.of(// typical non‑empty provider name
        Arguments.of("SUN", "SUN"), // empty string should be stored as‑is
        Arguments.of("", ""), // null should be stored as null
        Arguments.of(null, null));
    }

    /**
     * Verify that {@link SecureRandomFactoryBean#setProvider(String)} stores the
     * supplied provider name and that {@link SecureRandomFactoryBean#getProvider()}
     * returns the same value.
     */
    @Test
    void setProviderShouldStoreProviderName()throws Exception {
        // given
        String expectedProvider = SecureRandom.getInstance(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM).getProvider().getName();
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider name set via setProvider should be returned by getProvider");
    }

    /**
     * Setting a {@code null} provider should be allowed and result in a
     * {@code null} value from {@link SecureRandomFactoryBean#getProvider()}.
     */
    @Test
    void setProviderWithNullShouldResultInNullProvider() {
        // when
        factoryBean.setProvider(null);
        // then
        assertNull(factoryBean.getProvider(), "When setProvider(null) is called, getProvider() should return null");
    }

    /**
     * When a known provider is set, {@link SecureRandomFactoryBean#createSecureRandom()}
     * should succeed and produce a non‑null {@link SecureRandom} instance.
     */
    @Test
    void createSecureRandomUsesExplicitProvider() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        String providerName = SecureRandom.getInstance(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM).getProvider().getName();
        factoryBean.setProvider(providerName);
        // when
        SecureRandom sr = factoryBean.createSecureRandom();
        // then
        assertNotNull(sr, "SecureRandom instance should not be null when a valid provider is supplied");
        assertEquals(providerName, sr.getProvider().getName(), "The SecureRandom instance should be created using the explicitly set provider");
    }

    /**
     * Supplying an unknown provider name must cause {@link SecureRandomFactoryBean#createSecureRandom()}
     * to throw a {@link NoSuchProviderException}.
     */
    @Test
    void createSecureRandomWithUnknownProviderThrows() {
        // given
        String fakeProvider = FAKE_PROVIDER_NAME;
        factoryBean.setProvider(fakeProvider);
        // when / then
        NoSuchProviderException thrown = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Expected createSecureRandom() to throw NoSuchProviderException for an unknown provider");
        assertTrue(thrown.getMessage().contains(fakeProvider), "Exception message should contain the unknown provider name");
    }

    /**
     * Parameterized test that verifies typical, empty and {@code null}
     * provider values are stored unchanged and returned by {@link SecureRandomFactoryBean#getProvider()}.
     *
     * @param provider the value passed to {@code setProvider}
     * @param expected the expected result from {@code getProvider}
     */
    @ParameterizedTest(name = "[{index}] setProvider(''{0}'') → getProvider() = ''{1}''")
    @MethodSource("providerValues")
    void setProviderStoresVariousValues(String provider, String expected) {
        // when
        factoryBean.setProvider(provider);
        // then
        assertEquals(expected, factoryBean.getProvider(), () -> "Expected getProvider() to return " + (expected == null ? "null" : "'" + expected + "'"));
    }

    /**
     * Ensures that a later call to {@code setProvider} overwrites the earlier value.
     * This mirrors the JSON case where two successive calls are made.
     */
    @Test
    void setProviderOverwritesPreviousValue() {
        // first call – set to ProviderA
        factoryBean.setProvider("ProviderA");
        assertEquals("ProviderA", factoryBean.getProvider(), "After first setProvider call, getProvider should return ProviderA");
        // second call – set to ProviderB, should replace the previous value
        factoryBean.setProvider("ProviderB");
        assertEquals("ProviderB", factoryBean.getProvider(), "After second setProvider call, getProvider should return ProviderB");
    }
}