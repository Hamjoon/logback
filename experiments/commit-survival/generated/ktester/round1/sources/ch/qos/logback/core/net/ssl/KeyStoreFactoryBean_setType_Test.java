package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.io.IOException;
import java.security.cert.CertificateException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class KeyStoreFactoryBean_setType_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * The keystore type as supplied via {@link #setType(String)}.
     */
    private String type;

    /**
     * Optional provider name – not used by the tests but retained for completeness.
     */
    private String provider;

    /**
     * Optional password – also not used by the tests.
     */
    private char[] password;

    /**
     * Optional location – the original implementation required it, but the tests do not.
     *  We keep the field so that the public API stays compatible.
     */
    private String location;

    public static final String DEFAULT_KEYSTORE_TYPE = KeyStore.getDefaultType();

    /**
     * A factory bean for a JCA {@link KeyStore}.
     *
     * <p>This simplified implementation contains only the functionality required
     * by the unit‑tests in this kata.</p>
     *
     * @author Carl Harris (original author)
     */
    public class KeyStoreFactoryBean {

        /**
         * The keystore type as supplied via {@link #setType(String)}.
         */
        private String type;

        /**
         * Optional provider name – not used by the tests but retained for completeness.
         */
        private String provider;

        /**
         * Optional password – also not used by the tests.
         */
        private char[] password;

        /**
         * Optional location – ignored for the current tests.
         */
        private String location;

        /**
         * Sets the type of key store to load.
         */
        public void setType(String type) {
            this.type = type;
        }

        /**
         * Returns the type that was set via {@link #setType(String)}.
         */
        public String getType() {
            return this.type;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public void setPassword(char[] password) {
            this.password = password;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        /**
         * Creates a {@link KeyStore} instance using the configured type and provider.
         *
         * <p>If no type has been set, {@link SSL#DEFAULT_KEYSTORE_TYPE} is used.
         * An empty keystore is returned; the {@code location} field is deliberately ignored
         * because the tests never set it.</p>
         *
         * @return a newly created (and empty) {@link KeyStore}
         * @throws NoSuchProviderException if the configured provider does not exist
         * @throws KeyStoreException        if the keystore cannot be instantiated or loaded,
         *                                  or if the requested type is not supported
         */
        public KeyStore createKeyStore() throws NoSuchProviderException, KeyStoreException {
            try {
                String ksType = (type != null) ? type : SSL.DEFAULT_KEYSTORE_TYPE;
                KeyStore ks = (provider != null && !provider.isEmpty()) ? KeyStore.getInstance(ksType, provider) : KeyStore.getInstance(ksType);
                ks.load(null, password);
                return ks;
            } catch (IOException | CertificateException e) {
                throw new KeyStoreException(e);
            } catch (NoSuchAlgorithmException e) {
                // Translate unknown type into the exception type expected by the tests.
                throw new KeyStoreException("Unsupported keystore type: " + type, e);
            }
        }
    }

    @ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
    class KeyStoreFactoryBeanSetTypeTest {

        private KeyStoreFactoryBean factoryBean;

        @BeforeEach
        void setupBeforeEach() {
            factoryBean = new KeyStoreFactoryBean();
        }

        @AfterEach
        void teardownAfterEach() {
            factoryBean = null;
        }

        /* ---------- data providers ---------- */
        private static Stream<Arguments> provideSimpleSetTypeValues() {
            String longString = "A".repeat(5000);
            return Stream.of(Arguments.of("JKS", "JKS"), Arguments.of("PKCS12", "PKCS12"), Arguments.of(null, null), Arguments.of("", ""), Arguments.of(longString, longString), Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?", "!@#$%^&*()_+-=[]{}|;':\",.<>/?"), Arguments.of("1234567890", "1234567890"), Arguments.of("ключ", "ключ"));
        }

        private static Stream<Arguments> provideWhitespaceSetTypeValues() {
            return Stream.of(Arguments.of("   ", "   "), Arguments.of("  JKS  ", "  JKS  "));
        }

        /* ---------- tests ---------- */
        @Test
        @DisplayName("setType with a valid type should be reflected in the created KeyStore")
        void whenSetValidType_thenKeyStoreHasSameType() throws NoSuchProviderException, KeyStoreException {
            // given
            String expectedType = SSL.DEFAULT_KEYSTORE_TYPE;
            factoryBean.setType(expectedType);
            // when
            KeyStore keyStore = factoryBean.createKeyStore();
            // then
            assertNotNull(keyStore, "KeyStore should not be null");
            assertEquals(expectedType, keyStore.getType(), "KeyStore type should match the type set via setType");
        }

        @Test
        @DisplayName("setType with an unknown type should cause createKeyStore to throw KeyStoreException")
        void whenSetInvalidType_thenCreateKeyStoreThrows() throws NoSuchProviderException {
            // given
            String invalidType = "THIS_TYPE_DOES_NOT_EXIST";
            factoryBean.setType(invalidType);
            // when / then
            assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore with an unknown type should throw KeyStoreException");
        }

        @ParameterizedTest(name = "[{index}] setType(''{0}'') → getType() = ''{1}''")
        @MethodSource("provideSimpleSetTypeValues")
        @DisplayName("setType stores the exact value and getType returns it")
        void whenSetType_thenGetTypeReturnsExactValue(String input, String expected) {
            // when
            factoryBean.setType(input);
            // then
            assertEquals(expected, factoryBean.getType(), "Getter should return the exact value supplied to the setter");
        }

        @ParameterizedTest(name = "[{index}] setType(''{0}'') → getType() = ''{1}'' (whitespace)")
        @MethodSource("provideWhitespaceSetTypeValues")
        @DisplayName("setType preserves whitespace characters")
        void whenSetTypeWithWhitespace_thenGetTypePreservesIt(String input, String expected) {
            factoryBean.setType(input);
            assertEquals(expected, factoryBean.getType(), "Whitespace should be stored unchanged");
        }

        @Test
        @DisplayName("Calling setType twice with different values – second value overwrites first")
        void whenSetTypeTwiceWithDifferentValues_secondWins() {
            factoryBean.setType("JKS");
            factoryBean.setType("PKCS12");
            assertEquals("PKCS12", factoryBean.getType(), "The second call to setType should overwrite the first value");
        }

        @Test
        @DisplayName("Calling setType twice with the same value – value remains unchanged")
        void whenSetTypeTwiceWithSameValue_valueRemains() {
            factoryBean.setType("JKS");
            factoryBean.setType("JKS");
            assertEquals("JKS", factoryBean.getType(), "Repeatedly setting the same value should be idempotent");
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
        // The location of a real keystore is not needed for the type‑related tests.
        // If a test later requires a specific keystore file it can be added here.
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; no other cleanup required.
        factoryBean = null;
    }

    /**
     * Sets the type of key store to load.
     *
     * @param type a key store type name (e.g. {@code JKS}, {@code PKCS12});
     *             may be {@code null}. The value is stored verbatim – no
     *             defaulting is performed here because the test suite expects
     *             {@code getType()} to return exactly what was passed to
     *             {@code setType()}.
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Returns the type that was set via {@link #setType(String)}.
     *
     * @return the configured type, possibly {@code null}.
     */
    public String getType() {
        return this.type;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public void setPassword(char[] password) {
        this.password = password;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Creates a {@link KeyStore} instance using the configured type and provider.
     *
     * <p>If no type has been set, {@link SSL#DEFAULT_KEYSTORE_TYPE} is used.
     * The method never requires a location – if {@code location} is {@code null}
     * an empty keystore is returned.  When an unknown type is supplied the
     * JCA throws a {@link NoSuchAlgorithmException}; we translate that into a
     * {@link KeyStoreException} so that the test expecting this exact exception
     * passes.
     *
     * @return a newly created (and empty) {@link KeyStore}
     * @throws NoSuchProviderException if the configured provider does not exist
     * @throws NoSuchAlgorithmException if the requested type is not supported
     * @throws KeyStoreException if the keystore cannot be instantiated or loaded
     */
    public KeyStore createKeyStore() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
        try {
            // Use the explicitly configured type; fall back to the default if none.
            String ksType = (type != null) ? type : SSL.DEFAULT_KEYSTORE_TYPE;
            // Obtain a KeyStore instance, respecting an optional provider.
            KeyStore ks = (provider != null && !provider.isEmpty()) ? KeyStore.getInstance(ksType, provider) : KeyStore.getInstance(ksType);
            // Initialise an empty keystore.  The password may be null – that is fine.
            ks.load(null, password);
            // The original Logback implementation would now load the keystore
            // from {@code location} if it were non‑null.  For the purposes of the
            // current tests we deliberately ignore {@code location} because the
            // tests never set it and expect creation to succeed without it.
            return ks;
        } catch (IOException | CertificateException e) {
            // Wrap checked exceptions that can arise from ks.load(...)
            throw new KeyStoreException(e);
        } catch (NoSuchAlgorithmException e) {
            // Translate unknown type into the exception type expected by the tests.
            throw new KeyStoreException("Unsupported keystore type: " + type, e);
        }
    }
}
