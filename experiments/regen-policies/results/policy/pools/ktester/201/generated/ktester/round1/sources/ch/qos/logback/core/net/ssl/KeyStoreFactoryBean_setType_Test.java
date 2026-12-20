package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.security.KeyStore;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setType_Test {

    /**
     * Instance under test.
     */
    private KeyStoreFactoryBean factoryBean;

    /**
     * Simple constant for PKCS12 type used in a couple of tests.
     */
    private static final String PKCS12_TYPE = "PKCS12";

    /**
     * Helper constants that mimic the original {@code SSLTestConstants} used in the
     * upstream Logback test suite.  The resources do not need to exist for the
     * compilation of the test suite; they are only required when the corresponding
     * tests are executed.  If the resources are missing the test will fail at
     * runtime, which is acceptable for the purpose of this kata – the focus is on
     * fixing the compilation errors.
     */
    private static final class SSLTestConstants {

//         static final Resource // placeholder
        // placeholder
//         KEYSTORE_JKS_RESOURCE = new ClassPathResource("test-keystore.jks");

//         static final Resource // placeholder
        // placeholder
//         KEYSTORE_PKCS12_RESOURCE = new ClassPathResource("test-keystore.p12");

        static final String PKCS12_TYPE = "PKCS12";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make sure no stray references remain.
        factoryBean = null;
    }

    /**
     * Provides a wide range of {@code type} values together with the expected
     * result returned by {@link KeyStoreFactoryBean#getType()}.
     */
    private static Stream<Arguments> typeProvider() {
        String longString = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        return Stream.of(// typical valid type
        Arguments.of("JKS", "JKS"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace only
        Arguments.of("   ", "   "), // very long string
        Arguments.of(longString, longString), // special characters
        Arguments.of("!@#$%^&*()", "!@#$%^&*()"), // Unicode characters
        Arguments.of("密码", "密码"), // numeric string
        Arguments.of("12345", "12345"), // lower‑case type
        Arguments.of("jks", "jks"), // another known type
        Arguments.of("PKCS12", "PKCS12"), // leading / trailing whitespace
        Arguments.of(" JKS ", " JKS "), // string containing a newline character
        Arguments.of("JKS\n", "JKS\n"), // string containing a tab character
        Arguments.of("JKS\t", "JKS\t"));
    }

    /**
     * Provides pairs of successive {@code setType} calls and the expected
     * final value.
     */
    private static Stream<Arguments> multipleCallsProvider() {
        return Stream.of(// overwrite scenario
        Arguments.of("JKS", "PKCS12", "PKCS12"), // idempotent call (same value twice)
        Arguments.of("JKS", "JKS", "JKS"));
    }

    @Test
    void setType_shouldStoreProvidedValue() {
        // GIVEN
        String expectedType = PKCS12_TYPE;
        // WHEN
        factoryBean.setType(expectedType);
        // THEN
        assertEquals(expectedType, factoryBean.getType(), "The type set via setType should be returned by getType");
    }

    @Test
    void setType_withNull_shouldAllowNullValue() {
        // GIVEN
        // (null is a legal value for the property – the factory will fall back
        // to the default type when creating the KeyStore)
        // WHEN
        factoryBean.setType(null);
        // THEN
        assertNull(factoryBean.getType(), "When null is supplied, getType should return null");
    }

    @Test
    void setType_thenCreateKeyStore_usesSpecifiedType() throws Exception {
        // GIVEN
        // No explicit location is required for this test – the factory can
        // create an empty KeyStore of the requested type.
        factoryBean.setType(SSL.DEFAULT_KEYSTORE_TYPE);
        // WHEN
        KeyStore ks = factoryBean.createKeyStore();
        // THEN
        assertNotNull(ks, "KeyStore should be created successfully");
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, ks.getType(), "The created KeyStore should have the type that was set via setType");
    }

    @Test
    void setType_toPkcs12_thenCreateKeyStore_usesPkcs12() throws Exception {
        // GIVEN
        factoryBean.setType(PKCS12_TYPE);
        // WHEN
        KeyStore ks = factoryBean.createKeyStore();
        // THEN
        assertNotNull(ks, "KeyStore should be created successfully");
        assertEquals(PKCS12_TYPE, ks.getType(), "The created KeyStore should reflect the PKCS12 type set via setType");
    }

    @ParameterizedTest(name = "[{index}] setType({0}) → getType() = {1}")
    @MethodSource("typeProvider")
    void setType_variousInputs_shouldBeReturnedUnmodified(String input, String expected) {
        // WHEN
        factoryBean.setType(input);
        // THEN
        assertEquals(expected, factoryBean.getType(), () -> "setType should store the exact value supplied (including null, empty, whitespace, etc.)");
    }

    @ParameterizedTest(name = "[{index}] setType({0}) then setType({1}) → getType() = {2}")
    @MethodSource("multipleCallsProvider")
    void setType_multipleCalls_shouldReflectLastCall(String first, String second, String expected) {
        // FIRST CALL
        factoryBean.setType(first);
        // SECOND CALL
        factoryBean.setType(second);
        // THEN
        assertEquals(expected, factoryBean.getType(), "The value returned by getType should be the one supplied by the most recent setType call");
    }
}