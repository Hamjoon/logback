package ch.qos.logback.core.net.ssl;

import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setType_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private KeyStoreFactoryBean factoryBean;

    /**
     * Simple holder for test resources used by the original Logback test suite.
     * Only the constant name is required for compilation; the actual file does
     * not need to exist for the purposes of these unit‑tests.
     */
    private static class SSLTestConstants {

        /**
         * Path to a JKS keystore used in the original tests.
         */
        static final String KEYSTORE_JKS_RESOURCE = "src/test/resources/keystore.jks";
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        factoryBean = null;
    }

    /**
     * Supplies standard and edge‑case type values together with the expected result.
     */
    private static Stream<Arguments> provideStandardAndEdgeCases() {
        return Stream.of(// Standard type assignments
        Arguments.of("JKS", "JKS", "Standard non‑null type JKS"), Arguments.of("PKCS12", "PKCS12", "Standard non‑null type PKCS12"), // Edge‑case string values
        Arguments.of("", "", "Empty string should be stored unchanged"), Arguments.of(null, null, "Null value should be stored as null"));
    }

    /**
     * Supplies repeated‑call scenarios where the last invocation wins.
     */
    private static Stream<Arguments> provideRepeatedCalls() {
        return Stream.of(Arguments.of(new String[] { "JKS", "PKCS12" }, "PKCS12", "Second call overwrites first (JKS → PKCS12)"), Arguments.of(new String[] { "JKS", null }, null, "Second call overwrites first with null (JKS → null)"), Arguments.of(new String[] { "PKCS12", "PKCS12" }, "PKCS12", "Identical successive values keep the same value"));
    }

    /**
     * Supplies whitespace handling cases.
     */
    private static Stream<Arguments> provideWhitespaceCases() {
        return Stream.of(Arguments.of("   ", "   ", "String consisting solely of spaces"), Arguments.of(" JKS ", " JKS ", "String with leading and trailing spaces"));
    }

    /**
     * Supplies special characters and Unicode cases.
     */
    private static Stream<Arguments> provideSpecialAndUnicodeCases() {
        return Stream.of(Arguments.of("!@#$%^&*()_+", "!@#$%^&*()_+", "Special‑character string"), Arguments.of("密码库", "密码库", "Unicode string"));
    }

    /**
     * Verify that {@code setType} stores the supplied value and that it can be
     * retrieved via {@link KeyStoreFactoryBean#getType()}.
     */
    @Test
    void setType_ShouldStoreProvidedValue() {
        // given
        String expectedType = "JKS";
        // when
        factoryBean.setType(expectedType);
        // then
        assertEquals(expectedType, factoryBean.getType(), "The type set via setType should be returned by getType");
    }

    /**
     * Verify that calling {@code setType(null)} results in {@code getType()}
     * returning {@code null}. This matches the simple bean‑style contract of the
     * setter.
     */
    @Test
    void setType_WithNull_ShouldResultInNullType() {
        // given
        factoryBean.setType(null);
        // then
        assertNull(factoryBean.getType(), "When setType(null) is called, getType() should return null");
    }

    /**
     * When a valid type is set, {@link KeyStoreFactoryBean#createKeyStore()}
     * should honour that type and produce a non‑null {@link java.security.KeyStore}
     * instance.
     *
     * The test uses the JKS test resource that is bundled with the Logback test
     * suite.
     */
    @Test
    void createKeyStore_WithExplicitType_ShouldSucceed() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
        // given
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        // typically "JKS"
        factoryBean.setType(SSL.DEFAULT_KEYSTORE_TYPE);
        // when
        var keyStore = factoryBean.createKeyStore();
        // then
        assertNotNull(keyStore, "KeyStore should be created when a valid type is supplied");
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, factoryBean.getType(), "Factory bean should retain the explicitly set type");
    }

    /**
     * When an unsupported type is supplied, {@code createKeyStore()} is expected
     * to propagate a {@link KeyStoreException}. The exact exception type is
     * implementation‑dependent, but asserting that a {@code KeyStoreException}
     * (or a subclass) is thrown provides useful coverage.
     */
    @Test
    void createKeyStore_WithInvalidType_ShouldThrowKeyStoreException() {
        // given
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setType("NON_EXISTENT_TYPE");
        // when / then
        assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore with an unknown type should throw KeyStoreException");
    }

    @ParameterizedTest(name = "[{index}] setType({0}) → getType() = {1} ({2})")
    @MethodSource("provideStandardAndEdgeCases")
    void setType_StandardAndEdgeCases(String input, String expected, String description) {
        // when
        factoryBean.setType(input);
        // then
        assertEquals(expected, factoryBean.getType(), "Getter should return the exact value that was set. " + description);
    }

    @ParameterizedTest(name = "[{index}] setType sequence {0} → final getType() = {1} ({2})")
    @MethodSource("provideRepeatedCalls")
    void setType_RepeatedCalls(String[] inputs, String expectedFinal, String description) {
        // Apply each call in order
        for (String type : inputs) {
            factoryBean.setType(type);
        }
        // Verify the final stored value
        assertEquals(expectedFinal, factoryBean.getType(), "After repeated calls, the last value should be retained. " + description);
    }

    /**
     * Verifies that a freshly constructed bean reports a null type before any setter use.
     */
    @Test
    void getType_UninitializedState_ShouldReturnNull() {
        // No call to setType()
        assertNull(factoryBean.getType(), "A newly constructed KeyStoreFactoryBean should have a null type");
    }

    @ParameterizedTest(name = "[{index}] setType(''{0}'') → getType() = ''{1}'' ({2})")
    @MethodSource("provideWhitespaceCases")
    void setType_WhitespaceHandling(String input, String expected, String description) {
        factoryBean.setType(input);
        assertEquals(expected, factoryBean.getType(), "Whitespace should be preserved exactly. " + description);
    }

    @ParameterizedTest(name = "[{index}] setType(''{0}'') → getType() = ''{1}'' ({2})")
    @MethodSource("provideSpecialAndUnicodeCases")
    void setType_SpecialCharactersAndUnicode(String input, String expected, String description) {
        factoryBean.setType(input);
        assertEquals(expected, factoryBean.getType(), "Special characters and Unicode should be stored verbatim. " + description);
    }

    /**
     * Verifies handling of a very long string (1 KB).
     */
    @Test
    void setType_VeryLongString_ShouldStoreExactly() {
        // Build a 1024‑character string consisting of 'A'
        String longString = "A".repeat(1024);
        factoryBean.setType(longString);
        assertEquals(longString, factoryBean.getType(), "The long string should be stored and retrieved without truncation");
        assertEquals(1024, factoryBean.getType().length(), "Length of the stored string should be exactly 1024 characters");
    }
}
