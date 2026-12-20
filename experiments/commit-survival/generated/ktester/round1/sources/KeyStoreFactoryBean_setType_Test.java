package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setType_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
        // The location of a real keystore is not needed for the type‑related tests.
        // If a test later requires a specific keystore file it can be added here.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; no other cleanup required.
        factoryBean = null;
    }

    /**
     * Provides a range of typical and atypical inputs for {@code setType}
     * together with the expected value returned by {@code getType()}.
     */
    private static Stream<Arguments> provideSimpleSetTypeValues() {
        // very long input (5k characters)
        String longString = "A".repeat(5000);
        return Stream.of(arguments("JKS", "JKS"), arguments("PKCS12", "PKCS12"), arguments(null, null), arguments("", ""), arguments(longString, longString), arguments("!@#$%^&*()_+-=[]{}|;':\",.<>/?", "!@#$%^&*()_+-=[]{}|;':\",.<>/?"), arguments("1234567890", "1234567890"), // Cyrillic Unicode
        arguments("ключ", "ключ"));
    }

    private static Stream<Arguments> provideWhitespaceSetTypeValues() {
        return Stream.of(// three spaces
        arguments("   ", "   "), // leading/trailing spaces preserved
        arguments("  JKS  ", "  JKS  "));
    }

    @Test
    @DisplayName("setType with a valid type should be reflected in the created KeyStore")
    void whenSetValidType_thenKeyStoreHasSameType() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
        // given
        // typically "JKS"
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
    void whenSetInvalidType_thenCreateKeyStoreThrows() throws NoSuchProviderException, NoSuchAlgorithmException {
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
        // first call
        factoryBean.setType("JKS");
        // second call with a different value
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
