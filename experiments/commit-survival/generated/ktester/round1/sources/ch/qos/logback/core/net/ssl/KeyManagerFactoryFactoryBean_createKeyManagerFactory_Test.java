package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_createKeyManagerFactory_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh instance for every test guarantees isolation
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    /**
     * Supplies the parameter set for {@link #testCreateKeyManagerFactory}.
     */
//     private static Stream<Arguments> provideTestCases() {
//         return Stream.of(// Provider is null (default provider used)
//         Arguments.of("SunX509", null, ExpectedOutcome.SUCCESS, "When provider is null and a valid algorithm is supplied, a default provider should be used."), // Algorithm is null (should throw NullPointerException)
//         Arguments.of(null, null, ExpectedOutcome.NPE, "Null algorithm with null provider should propagate NullPointerException."), // Invalid provider name (NoSuchProviderException)
//         Arguments.of("SunX509", "non.existent.Provider", ExpectedOutcome.NO_SUCH_PROVIDER, "Non‑existent provider name should cause NoSuchProviderException."), // Valid provider and algorithm (default JDK SSL provider)
//         Arguments.of("SunX509", "SunJSSE", ExpectedOutcome.SUCCESS, "Valid algorithm and provider (SunX509 / SunJSSE) should produce a KeyManagerFactory."), // Invalid algorithm with valid provider (NoSuchAlgorithmException)
//         Arguments.of("NonExistentAlg", "SunJSSE", ExpectedOutcome.NO_SUCH_ALGO, "Existing provider but unknown algorithm should cause NoSuchAlgorithmException."), // Algorithm unsupported by default provider (NoSuchAlgorithmException)
//         Arguments.of("NonExistentAlg", null, ExpectedOutcome.NO_SUCH_ALGO, "Unknown algorithm with default provider should cause NoSuchAlgorithmException."), // Empty provider string (treated as invalid provider)
//         Arguments.of("SunX509", "", ExpectedOutcome.NO_SUCH_PROVIDER, "Empty provider string should be treated as an invalid provider."), // Blank algorithm string (NoSuchAlgorithmException)
//         Arguments.of("", null, ExpectedOutcome.NO_SUCH_ALGO, "Empty algorithm string should cause NoSuchAlgorithmException."), // Whitespace provider name (NoSuchProviderException)
//         Arguments.of("SunX509", "   ", ExpectedOutcome.NO_SUCH_PROVIDER, "Whitespace‑only provider name should cause NoSuchProviderException."), // Algorithm is null with non-null provider (should throw NullPointerException)
//         Arguments.of(null, "SunJSSE", ExpectedOutcome.NPE, "Null algorithm with a non‑null provider should throw NullPointerException."), // Empty algorithm string with valid provider (NoSuchAlgorithmException)
//         Arguments.of("", "SunJSSE", ExpectedOutcome.NO_SUCH_ALGO, "Empty algorithm string with a valid provider should cause NoSuchAlgorithmException."), // Blank algorithm string (whitespace) with valid provider (NoSuchAlgorithmException)
//         Arguments.of("   ", "SunJSSE", ExpectedOutcome.NO_SUCH_ALGO, "Whitespace‑only algorithm string with a valid provider should cause NoSuchAlgorithmException."));
//     }

    @Test
    @DisplayName("Default configuration returns a non‑null KeyManagerFactory")
    void testDefaults() throws Exception {
        assertNotNull(factoryBean.createKeyManagerFactory(), "Factory should create a KeyManagerFactory with default settings");
    }

    @Test
    @DisplayName("Explicit algorithm (default algorithm) returns a non‑null KeyManagerFactory")
    void testExplicitAlgorithm() throws Exception {
        factoryBean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        assertNotNull(factoryBean.createKeyManagerFactory(), "Factory should honour an explicitly set algorithm");
    }

    @Test
    @DisplayName("Explicit provider (default provider) returns a non‑null KeyManagerFactory")
    void testExplicitProvider() throws Exception {
        // obtain a concrete provider name from the default factory
        KeyManagerFactory defaultFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();
        factoryBean.setProvider(providerName);
        assertNotNull(factoryBean.createKeyManagerFactory(), "Factory should honour an explicitly set provider");
    }

    @Test
    @DisplayName("Invalid provider name throws NoSuchProviderException")
    void testInvalidProvider() {
        factoryBean.setProvider("non.existent.provider");
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyManagerFactory(), "An unknown provider should result in NoSuchProviderException");
    }

    @Test
    @DisplayName("Invalid algorithm name throws NoSuchAlgorithmException")
    void testInvalidAlgorithm() {
        factoryBean.setAlgorithm("completely.fake.Algorithm");
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createKeyManagerFactory(), "An unknown algorithm should result in NoSuchAlgorithmException");
    }

    @Test
    @DisplayName("Both algorithm and provider set correctly produce a KeyManagerFactory")
    void testAlgorithmAndProviderTogether() throws Exception {
        // Use the default algorithm and the provider obtained from the default factory
        String algorithm = KeyManagerFactory.getDefaultAlgorithm();
        KeyManagerFactory defaultFactory = KeyManagerFactory.getInstance(algorithm);
        String provider = defaultFactory.getProvider().getName();
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        assertNotNull(factoryBean.createKeyManagerFactory(), "Factory should create a KeyManagerFactory when both algorithm and provider are valid");
    }

    /**
     * Parameterised test that iterates over all groups/cases defined in the
     * supplied JSON.  Each case sets the {@code algorithm} and {@code provider}
     * properties (if the value is not {@code null}) and then either expects a
     * non‑null {@link KeyManagerFactory} or a specific exception.
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideTestCases")
//     void testCreateKeyManagerFactory(String algorithm, String provider, ExpectedOutcome expected, String description) {
//         // -----------------------------------------------------------------
//         // Arrange – set the bean's properties according to the test case.
//         // -----------------------------------------------------------------
//         if (algorithm != null) {
//             factoryBean.setAlgorithm(algorithm);
//         }
//         if (provider != null) {
//             factoryBean.setProvider(provider);
//         }
//         // -----------------------------------------------------------------
//         // Act & Assert – either expect a successful creation or an exception.
//         // -----------------------------------------------------------------
//         switch(expected) {
//             case SUCCESS:
//                 assertNotNull(factoryBean.createKeyManagerFactory(), () -> "Expected a non‑null KeyManagerFactory for case: " + description);
//                 break;
//             case NPE:
//                 assertThrows(NullPointerException.class, () -> factoryBean.createKeyManagerFactory(), () -> "Expected NullPointerException for case: " + description);
//                 break;
//             case NO_SUCH_ALGO:
//                 assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createKeyManagerFactory(), () -> "Expected NoSuchAlgorithmException for case: " + description);
//                 break;
//             case NO_SUCH_PROVIDER:
//                 assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyManagerFactory(), () -> "Expected NoSuchProviderException for case: " + description);
//                 break;
//             default:
//                 fail("Unhandled expected outcome: " + expected);
//         }
//     }
}