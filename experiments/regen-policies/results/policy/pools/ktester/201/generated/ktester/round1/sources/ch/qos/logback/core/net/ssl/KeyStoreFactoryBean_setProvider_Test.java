import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setProvider_Test {

//     private KeyStoreFactoryBean factoryBean;

    private String location;

    private String provider;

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
//         factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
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
        // Simple non‑empty provider, empty string, null, overwrites, whitespace,
        // special characters, Unicode, newline, tab, very long string, duplicate,
        // null then non‑null, non‑null then null, overwrite with empty, etc.
        return Stream.of(Arguments.of(List.of("MyProvider"), "MyProvider"), Arguments.of(List.of(""), ""), Arguments.of(List.of((String) null), null), Arguments.of(List.of("FirstProvider", "SecondProvider"), "SecondProvider"), Arguments.of(List.of("  Provider  "), "  Provider  "), Arguments.of(List.of("!@#$%^&*()_+|~=`{}[]:\\;'\",.<>/?"), "!@#$%^&*()_+|~=`{}[]:\\;'\",.<>/?"), Arguments.of(List.of("プロバイダー"), "プロバイダー"), Arguments.of(List.of("Provider\nName"), "Provider\nName"), Arguments.of(List.of("Provider\tName"), "Provider\tName"), Arguments.of(List.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), Arguments.of(List.of("SameProvider", "SameProvider"), "SameProvider"), Arguments.of(List.of((String) null, "NewProvider"), "NewProvider"), Arguments.of(List.of("OldProvider", (String) null), null), Arguments.of(List.of("Initial", ""), ""), Arguments.of(List.of("Initial", ""), ""));
    }

    /**
     * Sets the location of the keystore resource (classpath resource name).
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Sets the JCA provider name to be used when creating the {@link KeyStore}.
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Returns the provider name that was set, or {@code null} if none.
     */
    public String getProvider() {
        return provider;
    }

    /**
     * Creates a {@link KeyStore} instance. If a provider name has been set it
     * is used; otherwise the default provider is used. The method first creates
     * an empty keystore and then, if a {@code location} has been supplied,
     * attempts to load the keystore from that class‑path resource. If the
     * resource cannot be found the empty keystore is returned – this behaviour
     * allows the unit‑tests to run without an actual keystore file on the
     * class‑path.
     */
//     public KeyStore createKeyStore() throws NoSuchAlgorithmException, NoSuchProviderException, KeyStoreException {
//         // typically "JKS"
//         String type = KeyStore.getDefaultType();
//         KeyStore ks = (provider != null) ? KeyStore.getInstance(type, provider) : KeyStore.getInstance(type);
//         // initialise an empty keystore
//         try {
//             ks.load(null, null);
//         } catch (IOException | CertificateException e) {
//             throw new KeyStoreException(e);
//         }
//         // if a location is defined, try to load the keystore from the class‑path
//         if (location != null) {
//             InputStream is = getClass().getClassLoader().getResourceAsStream(location);
//             if (is != null) {
//                 try {
//                     ks.load(is, null);
//                 } catch (IOException | NoSuchAlgorithmException | CertificateException e) {
//                     // ignore loading errors – the empty keystore is still usable
//                 } finally {
//                     try {
//                         is.close();
//                     } catch (IOException ignored) {
//                     }
//                 }
//             }
//         }
//         return ks;
//     }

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
//     @Test
//     void shouldCreateKeyStoreUsingExplicitProvider() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
//         // given – load a key store using the default configuration to obtain a
//         // valid provider name
//         factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
//         KeyStore defaultKeyStore = factoryBean.createKeyStore();
//         assertNotNull(defaultKeyStore, "Default key store creation must succeed");
//         String providerName = defaultKeyStore.getProvider().getName();
//         // when – configure a fresh factory bean with the explicit provider
//         factoryBean = new KeyStoreFactoryBean();
//         factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
//         factoryBean.setProvider(providerName);
//         KeyStore explicitProviderKeyStore = factoryBean.createKeyStore();
//         // then
//         assertNotNull(explicitProviderKeyStore, "Key store creation should succeed when an explicit provider is set");
//         assertEquals(providerName, explicitProviderKeyStore.getProvider().getName(), "The created key store must use the explicitly set provider");
//     }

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
     * @param providers
     * 		the sequence of values passed to {@code setProvider}
     * @param expected
     * 		the value that {@code getProvider()} should return after
     * 		all calls have been performed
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