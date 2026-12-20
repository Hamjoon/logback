package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

class KeyStoreFactoryBean_setProvider_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
        // The location is not required for the tests that create a KeyStore without loading
        // an existing file, so we simply leave it unset (or you could set a dummy value).
        // factoryBean.setLocation("dummy/keystore.jks");
    }

    /**
     * Provides a stream of provider strings together with a description.
     * The expected value is simply the same string (or {@code null}) because
     * {@code setProvider} stores the value verbatim.
     */
    static Stream<Arguments> providerValues() {
        return Stream.of(// typical values
        Arguments.of("SunJSSE", "SunJSSE"), Arguments.of("BC", "BC"), // whitespace handling
        Arguments.of("", ""), Arguments.of("   ", "   "), Arguments.of("\t", "\t"), Arguments.of("\n", "\n"), // special characters
        Arguments.of("Prov!@#$$%^&*()_+", "Prov!@#$$%^&*()_+"), Arguments.of("Provider-123_", "Provider-123_"), // Unicode characters
        Arguments.of("提供者", "提供者"), Arguments.of("Пример", "Пример"), // extremely long string (1000 'a's)
        Arguments.of("a".repeat(1000), "a".repeat(1000)));
    }

    @Test
    void setProviderStoresValue() {
        String providerName = "SUN";
        factoryBean.setProvider(providerName);
        assertEquals(providerName, factoryBean.getProvider(), "The provider name should be stored and returned by getProvider()");
    }

    @Test
    void setProviderAcceptsNull() {
        // The method does not guard against null, it should simply store it.
        factoryBean.setProvider(null);
        assertNull(factoryBean.getProvider(), "When null is passed, getProvider() should return null");
    }

    @Test
    void createKeyStoreUsesExplicitProvider() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
        // First create a keystore with default settings to obtain a valid provider name.
        KeyStore defaultKeyStore = factoryBean.createKeyStore();
        String providerName = defaultKeyStore.getProvider().getName();
        // Now set the same provider explicitly and create a new keystore.
        factoryBean.setProvider(providerName);
        KeyStore explicitKeyStore = factoryBean.createKeyStore();
        assertNotNull(explicitKeyStore, "KeyStore should be created successfully");
        assertEquals(providerName, explicitKeyStore.getProvider().getName(), "The created KeyStore must use the explicitly set provider");
    }

    @Test
    void createKeyStoreWithInvalidProviderThrowsException() {
        // Use a provider name that does not exist.
        factoryBean.setProvider("non.existent.provider");
        // The createKeyStore method is specified to throw NoSuchProviderException
        // when an unknown provider is supplied.
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore with an unknown provider should throw NoSuchProviderException");
    }

    @ParameterizedTest(name = "[{index}] setProvider(''{0}'') should store the same value")
    @MethodSource("providerValues")
    void setProviderStoresVariousValues(String inputProvider, String expectedProvider) {
        factoryBean.setProvider(inputProvider);
        assertEquals(expectedProvider, factoryBean.getProvider(), () -> "Expected provider to be stored unchanged for input: '" + inputProvider + "'");
    }

    @Test
    void setProviderMultipleUpdates() {
        factoryBean.setProvider("FirstProvider");
        assertEquals("FirstProvider", factoryBean.getProvider(), "First update should be stored");
        factoryBean.setProvider("SecondProvider");
        assertEquals("SecondProvider", factoryBean.getProvider(), "Second update should overwrite the first");
        factoryBean.setProvider("ThirdProvider");
        assertEquals("ThirdProvider", factoryBean.getProvider(), "Third update should be the final stored value");
    }

    @Test
    void setProviderNullAfterNonNull() {
        factoryBean.setProvider("NonNullProvider");
        assertEquals("NonNullProvider", factoryBean.getProvider(), "Initial non‑null provider should be stored");
        factoryBean.setProvider(null);
        assertNull(factoryBean.getProvider(), "Subsequent null should replace the previously stored non‑null value");
    }

    @Test
    void setProviderDoesNotAffectOtherProperties() {
        // Set other properties first
        factoryBean.setLocation("/path/to/keystore");
        factoryBean.setType("JKS");
        factoryBean.setPassword("secret");
        // Now set the provider
        factoryBean.setProvider("CustomProvider");
        // Verify each getter returns the value that was set
        assertEquals("/path/to/keystore", factoryBean.getLocation(), "Location should remain unchanged");
        assertEquals("JKS", factoryBean.getType(), "Type should remain unchanged");
        assertEquals("secret", factoryBean.getPassword(), "Password should remain unchanged");
        assertEquals("CustomProvider", factoryBean.getProvider(), "Provider should be stored correctly");
    }

    @Test
    void setProviderVeryLongUnicodeString() {
        // repeat to create a long string
        String longUnicode = "非常に長いプロバイダー名".repeat(200);
        factoryBean.setProvider(longUnicode);
        assertEquals(longUnicode, factoryBean.getProvider(), "A very long Unicode provider name should be stored without alteration");
    }
}
