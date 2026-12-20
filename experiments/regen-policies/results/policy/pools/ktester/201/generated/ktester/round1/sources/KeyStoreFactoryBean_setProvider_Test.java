package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setProvider_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * Minimal stub providing the constant used by the original tests.
     */
    private static class SSLTestConstants {

        /**
         * Dummy location – the real tests would point to a valid keystore file.
         */
        static final String KEYSTORE_JKS_RESOURCE = "test-keystore.jks";
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the
        // test class tidy.
        factoryBean = null;
    }

    /**
     * Supplies the data for {@link #setProvider_multipleInvocations_behavesAsExpected}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>a {@code List<String>} representing the sequential arguments to {@code setProvider}</li>
     *   <li>the expected result of {@code getProvider()} after all calls</li>
     * </ul>
     */
    private static Stream<Arguments> provideSetProviderScenarios() {
        return Stream.of(// Simple non‑empty provider
        Arguments.of(List.of("MyProvider"), "MyProvider"), // Empty string
        Arguments.of(List.of(""), ""), // Null provider
        Arguments.of(List.of((String) null), null), // Overwrite with a different value
        Arguments.of(List.of("FirstProvider", "SecondProvider"), "SecondProvider"), // Provider with leading/trailing whitespace
        Arguments.of(List.of("  Provider  "), "  Provider  "), // Provider containing a variety of special characters
        Arguments.of(List.of("!@#$%^&*()_+|~=`{}[]:\\;\'\",.<>/?"), "!@#$%^&*()_+|~=`{}[]:\\;\'\",.<>/?"), // Unicode (Japanese) characters
        Arguments.of(List.of("プロバイダー"), "プロバイダー"), // Provider with a newline character
        Arguments.of(List.of("Provider\nName"), "Provider\nName"), // Provider with a tab character
        Arguments.of(List.of("Provider\tName"), "Provider\tName"), // Very long provider string (100 'a' characters)
        Arguments.of(List.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), // Same provider set twice
        Arguments.of(List.of("SameProvider", "SameProvider"), "SameProvider"), // Null first, then a non‑null provider
        Arguments.of(List.of((String) null, "NewProvider"), "NewProvider"), // Non‑null first, then null
        Arguments.of(List.of("OldProvider", (String) null), null), // Overwrite non‑empty provider with empty string
        Arguments.of(List.of("Initial", ""), ""), // Empty string after a non‑empty provider
        Arguments.of(List.of("Initial", ""), ""));
    }

    /**
     * Verify that the provider name supplied via {@code setProvider} is
     * returned by {@code getProvider}.
     */
    @Test
    void shouldStoreProviderName() {
        // given
        String expectedProvider = "SUN";
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider name should be stored and returned by getProvider()");
    }

    /**
     * Verify that a key store can be created after an explicit provider has been
     * set. The test loads a known keystore, extracts its provider name and then
     * configures a new {@link KeyStoreFactoryBean} with that provider. The created
     * key store must not be {@code null}.
     */
    @Test
    void shouldCreateKeyStoreUsingExplicitProvider() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
        // given – load a key store using the default configuration to obtain a
        // valid provider name
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        KeyStore defaultKeyStore = factoryBean.createKeyStore();
        assertNotNull(defaultKeyStore, "Default key store creation must succeed");
        String providerName = defaultKeyStore.getProvider().getName();
        // when – configure a fresh factory bean with the explicit provider
        // start with a clean instance
        factoryBean = new KeyStoreFactoryBean();
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setProvider(providerName);
        KeyStore explicitProviderKeyStore = factoryBean.createKeyStore();
        // then
        assertNotNull(explicitProviderKeyStore, "Key store creation should succeed when an explicit provider is set");
        assertEquals(providerName, explicitProviderKeyStore.getProvider().getName(), "The created key store must use the explicitly set provider");
    }

    /**
     * Verify that setting a {@code null} provider does not cause an exception
     * during key‑store creation – the factory should simply fall back to the
     * default provider resolution logic.
     */
    @Test
    void shouldHandleNullProviderGracefully() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
        // given
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setProvider(null);
        // when / then
        assertDoesNotThrow(() -> {
            KeyStore ks = factoryBean.createKeyStore();
            assertNotNull(ks, "Key store should be created even when provider is null");
        });
    }

    /**
     * Executes a series of {@code setProvider} calls (one or more) and asserts
     * that the final value returned by {@code getProvider()} matches the expected
     * result.
     *
     * @param providers the sequence of values passed to {@code setProvider}
     * @param expected  the value that {@code getProvider()} should return after
     *                  all calls have been performed
     */
    @ParameterizedTest(name = "{index} => providers={0}, expected={1}")
    @MethodSource("provideSetProviderScenarios")
    void setProvider_multipleInvocations_behavesAsExpected(List<String> providers, String expected) {
        // Apply each provider value in order
        for (String p : providers) {
            factoryBean.setProvider(p);
        }
        // Verify the final stored value
        if (expected == null) {
            assertNull(factoryBean.getProvider(), "Expected provider to be null after calls " + providers);
        } else {
            assertEquals(expected, factoryBean.getProvider(), "Provider mismatch after calls " + providers);
        }
    }
}
