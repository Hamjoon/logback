package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

class KeyStoreFactoryBean_setProvider_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * Path to the keystore file – may be {@code null} when an empty keystore is desired.
     */
    private String location;

    /**
     * Type of the keystore, e.g. {@code JKS}. Defaults to {@code JKS}.
     */
    private String type = "JKS";

    /**
     * Password used to protect the keystore – may be {@code null}.
     */
    private String password;

    /**
     * Optional JCA provider name.
     */
    private String provider;

//     @BeforeEach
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
//     static Stream<Arguments> providerValues() {
//         return // typical values
//         Stream.// typical values
//         of(// whitespace handling
//         Arguments.of("SunJSSE", "SunJSSE"), // whitespace handling
//         Arguments.of("BC", "BC"), // special characters
//         Arguments.of("", ""), // special characters
//         Arguments.of("   ", "   "), // special characters
//         Arguments.of("\t", "\t"), // special characters
//         Arguments.of("\n", "\n"), // Unicode characters
//         Arguments.of("Prov!@#$$%^&*()_+", "Prov!@#$$%^&*()_+"), // Unicode characters
//         Arguments.of("Provider-123_", "Provider-123_"), // extremely long string (1000 'a's)
//         Arguments.of("提供者", "提供者"), // extremely long string (1000 'a's)
//         Arguments.of("Пример", "Пример"), Arguments.of("a".repeat(1000), "a".repeat(1000)));
//     }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    public void setType(String type) {
        if (type != null && !type.isEmpty()) {
            this.type = type;
        }
    }

    public String getType() {
        return type;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    /**
     * Sets the JCA key store provider name.
     *
     * @param provider name of the JCA provider to utilize in creating the key store
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Gets the JCA key store provider name.
     *
     * @return provider name or {@code null} if no provider has been configured
     */
    public String getProvider() {
        return provider;
    }

    /**
     * Creates a {@link KeyStore} instance using the configured properties.
     *
     * <p>If {@code location} is {@code null} an empty keystore is created and
     * initialised with {@code load(null, password)}.  If a location is supplied
     * the keystore is loaded from that file.
     *
     * @return a fully initialised {@link KeyStore}
     * @throws NoSuchProviderException   if the configured provider does not exist
     * @throws NoSuchAlgorithmException  if the algorithm for the requested type is not available
     * @throws KeyStoreException         for any other keystore‑related problem
     */
    public KeyStore createKeyStore() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
        // -----------------------------------------------------------------
        // 1. Obtain a KeyStore instance, respecting the optional provider.
        // -----------------------------------------------------------------
        KeyStore keyStore;
        if (provider != null) {
            // This call will throw NoSuchProviderException if the name is unknown.
            keyStore = KeyStore.getInstance(type, provider);
        } else {
            keyStore = KeyStore.getInstance(type);
        }
        // -----------------------------------------------------------------
        // 2. Initialise the keystore.
        // -----------------------------------------------------------------
        char[] pwdChars = (password != null) ? password.toCharArray() : null;
        try {
            if (location != null) {
                // Load the keystore from the supplied file.
                try (InputStream is = new FileInputStream(location)) {
                    keyStore.load(is, pwdChars);
                }
            } else {
                // No location – create an empty keystore.
                keyStore.load(null, pwdChars);
            }
        } catch (IOException e) {
            // Wrap I/O problems (including file‑not‑found) in a KeyStoreException.
            throw new KeyStoreException("Failed to load keystore", e);
        } catch (NoSuchProviderException | NoSuchAlgorithmException | KeyStoreException e) {
            // Propagate the declared exceptions unchanged.
            throw e;
        } catch (Exception e) {
            // Any other unexpected exception is wrapped.
            throw new KeyStoreException("Unexpected error while creating keystore", e);
        }
        return keyStore;
    }

//     @Test
//     void setProviderStoresValue() {
//         String providerName = "SUN";
//         factoryBean.setProvider(providerName);
//         assertEquals(providerName, factoryBean.getProvider(), "The provider name should be stored and returned by getProvider()");
//     }

//     @Test
//     void setProviderAcceptsNull() {
//         // The method does not guard against null, it should simply store it.
//         factoryBean.setProvider(null);
//         assertNull(factoryBean.getProvider(), "When null is passed, getProvider() should return null");
//     }

//     @Test
//     void createKeyStoreUsesExplicitProvider() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
//         // First create a keystore with default settings to obtain a valid provider name.
//         KeyStore defaultKeyStore = factoryBean.createKeyStore();
//         String providerName = defaultKeyStore.getProvider().getName();
//         // Now set the same provider explicitly and create a new keystore.
//         factoryBean.setProvider(providerName);
//         KeyStore explicitKeyStore = factoryBean.createKeyStore();
//         assertNotNull(explicitKeyStore, "KeyStore should be created successfully");
//         assertEquals(providerName, explicitKeyStore.getProvider().getName(), "The created KeyStore must use the explicitly set provider");
//     }

//     @Test
//     void createKeyStoreWithInvalidProviderThrowsException() {
//         // Use a provider name that does not exist.
//         factoryBean.setProvider("non.existent.provider");
//         // The createKeyStore method is specified to throw NoSuchProviderException
//         // when an unknown provider is supplied.
//         assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore with an unknown provider should throw NoSuchProviderException");
//     }

//     @ParameterizedTest(name = "[{index}] setProvider(''{0}'') should store the same value")
//     @MethodSource("providerValues")
//     void setProviderStoresVariousValues(String inputProvider, String expectedProvider) {
//         factoryBean.setProvider(inputProvider);
//         assertEquals(expectedProvider, factoryBean.getProvider(), () -> "Expected provider to be stored unchanged for input: '" + inputProvider + "'");
//     }

//     @Test
//     void setProviderMultipleUpdates() {
//         factoryBean.setProvider("FirstProvider");
//         assertEquals("FirstProvider", factoryBean.getProvider(), "First update should be stored");
//         factoryBean.setProvider("SecondProvider");
//         assertEquals("SecondProvider", factoryBean.getProvider(), "Second update should overwrite the first");
//         factoryBean.setProvider("ThirdProvider");
//         assertEquals("ThirdProvider", factoryBean.getProvider(), "Third update should be the final stored value");
//     }

//     @Test
//     void setProviderNullAfterNonNull() {
//         factoryBean.setProvider("NonNullProvider");
//         assertEquals("NonNullProvider", factoryBean.getProvider(), "Initial non‑null provider should be stored");
//         factoryBean.setProvider(null);
//         assertNull(factoryBean.getProvider(), "Subsequent null should replace the previously stored non‑null value");
//     }

//     @Test
//     void setProviderDoesNotAffectOtherProperties() {
//         // Set other properties first
//         factoryBean.setLocation("/path/to/keystore");
//         factoryBean.setType("JKS");
//         factoryBean.setPassword("secret");
//         // Now set the provider
//         factoryBean.setProvider("CustomProvider");
//         // Verify each getter returns the value that was set
//         assertEquals("/path/to/keystore", factoryBean.getLocation(), "Location should remain unchanged");
//         assertEquals("JKS", factoryBean.getType(), "Type should remain unchanged");
//         assertEquals("secret", factoryBean.getPassword(), "Password should remain unchanged");
//         assertEquals("CustomProvider", factoryBean.getProvider(), "Provider should be stored correctly");
//     }

//     @Test
//     void setProviderVeryLongUnicodeString() {
//         // repeat to create a long string
//         String longUnicode = "非常に長いプロバイダー名".repeat(200);
//         factoryBean.setProvider(longUnicode);
//         assertEquals(longUnicode, factoryBean.getProvider(), "A very long Unicode provider name should be stored without alteration");
//     }
}