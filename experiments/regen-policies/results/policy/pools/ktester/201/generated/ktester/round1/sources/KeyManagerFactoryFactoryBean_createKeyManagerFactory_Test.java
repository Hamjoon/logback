package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import javax.net.ssl.KeyManagerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_createKeyManagerFactory_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @Nested
    @DisplayName("Provider is null – normal flow")
    class ProviderIsNullNormalFlow {

        static Stream<Arguments> providerIsNullCases() {
            return Stream.of(// valid algorithm, provider == null → success
            Arguments.of("SunX509", null, null, "KeyManagerFactory instance created via KeyManagerFactory.getInstance(\"SunX509\")"), // invalid algorithm, provider == null → NoSuchAlgorithmException
            Arguments.of("InvalidAlgorithm", null, NoSuchAlgorithmException.class, "NoSuchAlgorithmException"));
        }

        @ParameterizedTest(name = "[{index}] algorithm=''{0}'', provider=null → {3}")
        @MethodSource("providerIsNullCases")
        void testProviderIsNull(String algorithm, String provider, Class<? extends Throwable> expectedException, String description)throws Exception {
            // Arrange
            factoryBean.setAlgorithm(algorithm);
            // provider is left null (default)
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory(algorithm, provider, expectedException)) {
                // Act & Assert
                if (expectedException == null) {
                    assertNotNull(factoryBean.createKeyManagerFactory(), "Expected a non‑null KeyManagerFactory for algorithm='" + algorithm + "'");
                } else {
                    assertThrows(expectedException, () -> factoryBean.createKeyManagerFactory(), "Expected exception " + expectedException.getSimpleName() + " for algorithm='" + algorithm + "'");
                }
            }
        }
    }

    @Nested
    @DisplayName("Provider is non‑null – normal flow")
    class ProviderIsNonNullNormalFlow {

        static Stream<Arguments> providerIsNonNullSuccessCases() {
            return Stream.of(// valid algorithm & valid provider → success
            Arguments.of("SunX509", "SunJSSE", "KeyManagerFactory instance created via KeyManagerFactory.getInstance(\"SunX509\", \"SunJSSE\")"));
        }

        @ParameterizedTest(name = "[{index}] algorithm=''{0}'', provider=''{1}'' → {2}")
        @MethodSource("providerIsNonNullSuccessCases")
        void testProviderIsNonNullSuccess(String algorithm, String provider, String description)throws Exception {
            // Arrange
            factoryBean.setAlgorithm(algorithm);
            factoryBean.setProvider(provider);
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory(algorithm, provider, null)) {
                // Act
                KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
                // Assert
                assertNotNull(kmf, "Factory should return a non‑null instance when both algorithm and provider are valid");
            }
        }
    }

    @Nested
    @DisplayName("Provider is non‑null – exception scenarios")
    class ProviderIsNonNullExceptionScenarios {

        static Stream<Arguments> providerIsNonNullExceptionCases() {
            return Stream.of(// invalid algorithm, valid provider → NoSuchAlgorithmException
            Arguments.of("InvalidAlgorithm", "SunJSSE", NoSuchAlgorithmException.class, "NoSuchAlgorithmException"), // valid algorithm, invalid provider → NoSuchProviderException
            Arguments.of("SunX509", "InvalidProvider", NoSuchProviderException.class, "NoSuchProviderException"));
        }

        @ParameterizedTest(name = "[{index}] algorithm=''{0}'', provider=''{1}'' → {3}")
        @MethodSource("providerIsNonNullExceptionCases")
        void testProviderIsNonNullExceptions(String algorithm, String provider, Class<? extends Throwable> expectedException, String description) {
            // Arrange
            factoryBean.setAlgorithm(algorithm);
            factoryBean.setProvider(provider);
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory(algorithm, provider, expectedException)) {
                // Act & Assert
                assertThrows(expectedException, () -> factoryBean.createKeyManagerFactory(), "Expected exception " + expectedException.getSimpleName() + " for algorithm='" + algorithm + "', provider='" + provider + "'");
            }
        }
    }

    @Nested
    @DisplayName("Algorithm is null – exception scenarios")
    class AlgorithmIsNullExceptionScenarios {

        static Stream<Arguments> algorithmIsNullCases() {
            return Stream.of(// both null → NullPointerException (single‑arg overload)
            Arguments.of(null, null, NullPointerException.class, "NullPointerException"), // algorithm null, provider non‑null → NullPointerException (two‑arg overload)
            Arguments.of(null, "SunJSSE", NullPointerException.class, "NullPointerException"));
        }

        @ParameterizedTest(name = "[{index}] algorithm=null, provider=''{1}'' → {2}")
        @MethodSource("algorithmIsNullCases")
        void testAlgorithmIsNull(String algorithm, String provider, Class<? extends Throwable> expectedException, String description) {
            // Arrange
            factoryBean.setAlgorithm(algorithm);
            factoryBean.setProvider(provider);
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory(algorithm, provider, expectedException)) {
                // Act & Assert
                assertThrows(expectedException, () -> factoryBean.createKeyManagerFactory(), "Expected NullPointerException when algorithm is null");
            }
        }
    }

    @Nested
    @DisplayName("Algorithm is empty string – exception scenarios")
    class AlgorithmIsEmptyStringScenarios {

        static Stream<Arguments> algorithmEmptyCases() {
            return Stream.of(// empty algorithm, provider null → NoSuchAlgorithmException
            Arguments.of("", null, NoSuchAlgorithmException.class, "NoSuchAlgorithmException"), // empty algorithm, provider non‑null → NoSuchAlgorithmException
            Arguments.of("", "SunJSSE", NoSuchAlgorithmException.class, "NoSuchAlgorithmException"));
        }

        @ParameterizedTest(name = "[{index}] algorithm=''{0}'', provider=''{1}'' → {3}")
        @MethodSource("algorithmEmptyCases")
        void testAlgorithmEmptyString(String algorithm, String provider, Class<? extends Throwable> expectedException, String description) {
            // Arrange
            factoryBean.setAlgorithm(algorithm);
            factoryBean.setProvider(provider);
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory(algorithm, provider, expectedException)) {
                // Act & Assert
                assertThrows(expectedException, () -> factoryBean.createKeyManagerFactory(), "Expected " + expectedException.getSimpleName() + " for empty algorithm");
            }
        }
    }

    @Nested
    @DisplayName("Provider is empty string – exception scenarios")
    class ProviderIsEmptyStringScenarios {

        static Stream<Arguments> providerEmptyCases() {
            return Stream.of(// valid algorithm, empty provider → NoSuchProviderException
            Arguments.of("SunX509", "", NoSuchProviderException.class, "NoSuchProviderException"), // invalid algorithm, empty provider → NoSuchProviderException (provider checked first)
            Arguments.of("InvalidAlgorithm", "", NoSuchProviderException.class, "NoSuchProviderException"));
        }

        @ParameterizedTest(name = "[{index}] algorithm=''{0}'', provider=''{1}'' → {3}")
        @MethodSource("providerEmptyCases")
        void testProviderEmptyString(String algorithm, String provider, Class<? extends Throwable> expectedException, String description) {
            // Arrange
            factoryBean.setAlgorithm(algorithm);
            factoryBean.setProvider(provider);
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory(algorithm, provider, expectedException)) {
                // Act & Assert
                assertThrows(expectedException, () -> factoryBean.createKeyManagerFactory(), "Expected NoSuchProviderException for empty provider");
            }
        }
    }

    @Nested
    @DisplayName("Both algorithm and provider are empty strings")
    class BothEmptyStrings {

        @Test
        void testBothEmptyStrings() {
            // Arrange
            factoryBean.setAlgorithm("");
            factoryBean.setProvider("");
            // According to the specification, provider validation happens first,
            // resulting in NoSuchProviderException.
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory("", "", NoSuchProviderException.class)) {
                // Act & Assert
                assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyManagerFactory(), "Expected NoSuchProviderException when both algorithm and provider are empty");
            }
        }
    }

    @Nested
    @DisplayName("Algorithm contains only whitespace – exception scenario")
    class AlgorithmWhitespaceScenarios {

        static Stream<Arguments> algorithmWhitespaceCases() {
            return Stream.of(// whitespace algorithm, provider null → NoSuchAlgorithmException
            Arguments.of("   ", null, NoSuchAlgorithmException.class, "NoSuchAlgorithmException"), // whitespace algorithm, provider non‑null → NoSuchAlgorithmException
            Arguments.of("   ", "SunJSSE", NoSuchAlgorithmException.class, "NoSuchAlgorithmException"));
        }

        @ParameterizedTest(name = "[{index}] algorithm=''{0}'', provider=''{1}'' → {3}")
        @MethodSource("algorithmWhitespaceCases")
        void testAlgorithmWhitespace(String algorithm, String provider, Class<? extends Throwable> expectedException, String description) {
            // Arrange
            factoryBean.setAlgorithm(algorithm);
            factoryBean.setProvider(provider);
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory(algorithm, provider, expectedException)) {
                // Act & Assert
                assertThrows(expectedException, () -> factoryBean.createKeyManagerFactory(), "Expected " + expectedException.getSimpleName() + " for whitespace‑only algorithm");
            }
        }
    }

    @Nested
    @DisplayName("Provider contains only whitespace – exception scenario")
    class ProviderWhitespaceScenario {

        @Test
        void testProviderWhitespaceOnly() {
            // Arrange
            factoryBean.setAlgorithm("SunX509");
            factoryBean.setProvider("   ");
            // Provider validation fails first → NoSuchProviderException.
            try (MockedStatic<KeyManagerFactory> mocked = mockStaticFactory("SunX509", "   ", NoSuchProviderException.class)) {
                // Act & Assert
                assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyManagerFactory(), "Expected NoSuchProviderException for whitespace‑only provider");
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh instance for every test guarantees isolation.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        factoryBean = null;
    }

    /**
     * Configures a {@code MockedStatic<KeyManagerFactory>} that mimics the
     * behaviour described by a single test case.
     *
     * @param algorithm the algorithm supplied to the bean (may be {@code null})
     * @param provider  the provider supplied to the bean (may be {@code null})
     * @param expectedException the exception class that the static call should
     *                          throw, or {@code null} if a successful instance is
     *                          expected.
     * @return a {@link MockedStatic} that must be closed by the caller (try‑with‑resources).
     */
    private static MockedStatic<KeyManagerFactory> mockStaticFactory(String algorithm, String provider, Class<? extends Throwable> expectedException) {
        MockedStatic<KeyManagerFactory> mocked = Mockito.mockStatic(KeyManagerFactory.class);
        // Prepare the mock return value – a dummy KeyManagerFactory instance.
        KeyManagerFactory dummyFactory = Mockito.mock(KeyManagerFactory.class);
        // Decide which overload will be called based on provider null‑ness.
        if (provider == null) {
            if (expectedException == null) {
                mocked.when(() -> KeyManagerFactory.getInstance(algorithm)).thenReturn(dummyFactory);
            } else {
                mocked.when(() -> KeyManagerFactory.getInstance(algorithm)).thenThrow(expectedException);
            }
        } else {
            if (expectedException == null) {
                mocked.when(() -> KeyManagerFactory.getInstance(algorithm, provider)).thenReturn(dummyFactory);
            } else {
                mocked.when(() -> KeyManagerFactory.getInstance(algorithm, provider)).thenThrow(expectedException);
            }
        }
        return mocked;
    }

    /**
     * Verify that the factory can create a {@link KeyManagerFactory}
     * using the default configuration (no explicit algorithm or provider).
     */
    @Test
    void testDefaults() throws NoSuchProviderException, NoSuchAlgorithmException {
        assertNotNull(factoryBean.createKeyManagerFactory(), "Factory should create a non‑null KeyManagerFactory with default settings");
    }

    /**
     * Verify that an explicit algorithm (the JDK default algorithm) can be set
     * and that the factory still creates a {@link KeyManagerFactory}.
     */
    @Test
    void testExplicitAlgorithm() throws NoSuchProviderException, NoSuchAlgorithmException {
        factoryBean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        assertNotNull(factoryBean.createKeyManagerFactory(), "Factory should create a non‑null KeyManagerFactory when an explicit algorithm is set");
    }

    /**
     * Verify that an explicit provider can be set (using the provider of the
     * default {@link KeyManagerFactory}) and that the factory still creates a
     * {@link KeyManagerFactory}.
     */
    @Test
    void testExplicitProvider() throws NoSuchProviderException, NoSuchAlgorithmException {
        // Obtain a concrete instance to discover the provider name.
        KeyManagerFactory defaultFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();
        factoryBean.setProvider(providerName);
        assertNotNull(factoryBean.createKeyManagerFactory(), "Factory should create a non‑null KeyManagerFactory when an explicit provider is set");
    }
}