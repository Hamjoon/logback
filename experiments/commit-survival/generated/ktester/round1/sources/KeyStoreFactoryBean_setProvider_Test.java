package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setProvider_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private KeyStoreFactoryBean factoryBean;

    /**
     * Common test data: a keystore resource that is known to exist in the test
     * class‑path.  The same resource is used by the original Logback test suite.
     */
//     private static final String JKS_LOCATION = SSLTestConstants.KEYSTORE_JKS_RESOURCE;

//     private static final String PKCS12_LOCATION = SSLTestConstants.KEYSTORE_PKCS12_RESOURCE;

//     private static final String PKCS12_TYPE = SSLTestConstants.PKCS12_TYPE;

    private static final String DEFAULT_PASSWORD = SSL.DEFAULT_KEYSTORE_PASSWORD;

    private static final String DEFAULT_TYPE = SSL.DEFAULT_KEYSTORE_TYPE;

//     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

    /**
     * Supplies a stream of arguments for {@link #setProviderGetterBehaviour(String, String)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the value passed to {@code setProvider}</li>
     *   <li>the expected value returned by {@code getProvider}</li>
     * </ul>
     */
    private static Stream<Arguments> providerSetterGetterProvider() {
        String longString = "a".repeat(10_000);
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\\\",./<>?";
        return Stream.of(// normal non‑empty provider
        Arguments.of("MyProvider", "MyProvider"), // empty string
        Arguments.of("", ""), // null provider
        Arguments.of(null, null), // whitespace only
        Arguments.of("   ", "   "), // very long string (10,000 'a's)
        Arguments.of(longString, longString), // wide range of special characters
        Arguments.of(specialChars, specialChars), // string starting with a newline character
        Arguments.of("\nProvider", "\nProvider"), // non‑ASCII Unicode characters (Chinese)
        Arguments.of("提供者", "提供者"), // leading and trailing whitespace
        Arguments.of("  Provider  ", "  Provider  "), // alphanumeric with underscore and exclamation mark
        Arguments.of("Provider_123!", "Provider_123!"));
    }

    /**
     * Verify that after calling {@code setProvider(String)} the provider name
     * is stored and later used by {@code createKeyStore()}.
     */
//     @Test
//     void setProviderShouldBeHonouredWhenCreatingKeyStore() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
//         // GIVEN – a factory bean with a known keystore location
//         factoryBean.setLocation(JKS_LOCATION);
//         // WHEN – we create a keystore to discover its provider name
//         KeyStore firstKeyStore = factoryBean.createKeyStore();
//         String providerName = firstKeyStore.getProvider().getName();
//         // AND – we set that provider explicitly on the same factory instance
//         factoryBean.setProvider(providerName);
//         // THEN – the getter must return the same value we set
//         Assertions.assertEquals(providerName, factoryBean.getProvider(), "Provider getter should return the value supplied via setProvider");
//         // AND – creating a new keystore must succeed and use the same provider
//         KeyStore secondKeyStore = factoryBean.createKeyStore();
//         Assertions.assertNotNull(secondKeyStore, "KeyStore should be created successfully");
//         Assertions.assertEquals(providerName, secondKeyStore.getProvider().getName(), "Created KeyStore should use the explicitly set provider");
//     }

    /**
     * Verify that setting a provider that does not exist results in the expected
     * {@link NoSuchProviderException} when {@code createKeyStore()} is invoked.
     */
//     @Test
//     void setInvalidProviderShouldCauseNoSuchProviderException() throws NoSuchAlgorithmException, KeyStoreException {
//         // GIVEN – a valid keystore location but an unknown provider name
//         factoryBean.setLocation(JKS_LOCATION);
//         factoryBean.setProvider("non.existent.provider");
//         // WHEN / THEN – creating the keystore must fail with NoSuchProviderException
//         Assertions.assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore with an unknown provider should throw NoSuchProviderException");
//     }

    /**
     * Verify that setting {@code null} as provider does not interfere with the
     * default provider resolution.
     */
//     @Test
//     void setNullProviderFallsBackToDefault() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
//         // GIVEN – a valid location and an explicit null provider
//         factoryBean.setLocation(JKS_LOCATION);
//         factoryBean.setProvider(null);
//         // WHEN – we create the keystore
//         KeyStore ks = factoryBean.createKeyStore();
//         // THEN – the keystore is created and the provider is whatever the JDK supplies
//         Assertions.assertNotNull(ks, "KeyStore should be created even when provider is null");
//         Assertions.assertNotNull(ks.getProvider(), "Provider should be non‑null for a successfully created KeyStore");
//     }

    /**
     * Verify that the provider can be set after the keystore has already been
     * created once; subsequent creations must respect the new provider.
     */
//     @Test
//     void providerCanBeChangedBetweenCreations() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
//         // GIVEN – first creation with default provider
//         factoryBean.setLocation(JKS_LOCATION);
//         KeyStore first = factoryBean.createKeyStore();
//         String originalProvider = first.getProvider().getName();
//         // AND – a different keystore type (PKCS12) that typically uses a different provider
//         factoryBean.setLocation(PKCS12_LOCATION);
//         factoryBean.setType(PKCS12_TYPE);
//         // SunJSSE is commonly present; adjust if unavailable
//         factoryBean.setProvider("SunJSSE");
//         // WHEN – create the second keystore
//         KeyStore second = factoryBean.createKeyStore();
//         // THEN – the second keystore should have the provider we explicitly set
//         Assertions.assertNotNull(second, "Second KeyStore should be created");
//         Assertions.assertEquals("SunJSSE", second.getProvider().getName(), "Second KeyStore should use the explicitly set provider");
//         // AND – the provider differs from the first one (if the environment provides SunJSSE)
//         Assertions.assertNotEquals(originalProvider, second.getProvider().getName(), "Provider should have changed after setProvider call");
//     }

    /**
     * Verifies that {@link KeyStoreFactoryBean#setProvider(String)} stores the
     * supplied value verbatim and that {@link KeyStoreFactoryBean#getProvider()}
     * returns exactly the same value.
     *
     * @param input    the value supplied to {@code setProvider}
     * @param expected the value expected from {@code getProvider}
     */
//     @ParameterizedTest(name = "[{index}] setProvider({0}) → getProvider() = {1}")
//     @MethodSource("providerSetterGetterProvider")
//     void setProviderGetterBehaviour(String input, String expected) {
//         // WHEN – set the provider
//         factoryBean.setProvider(input);
//         // THEN – getter must return the exact same reference/value
//         Assertions.assertEquals(expected, factoryBean.getProvider(), "getProvider() should return the value that was set via setProvider()");
//     }

    /**
     * Special case: calling {@code setProvider} twice – the last call should win.
     */
//     @Test
//     void setProviderMultipleCalls_LastValueWins() {
//         // FIRST call
//         factoryBean.setProvider("First");
//         // SECOND call overwrites the first
//         factoryBean.setProvider("Second");
//         // EXPECT the getter to reflect the most recent value
//         Assertions.assertEquals("Second", factoryBean.getProvider(), "The provider value should be overwritten by the second setProvider call");
//     }
}