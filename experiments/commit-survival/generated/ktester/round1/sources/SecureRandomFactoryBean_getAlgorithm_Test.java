package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class SecureRandomFactoryBean_getAlgorithm_Test {

    private SecureRandomFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        factoryBean = null;
    }

    /**
     * Supplies test arguments for {@link #getAlgorithmReturnsSetValue(String, String)}.
     *
     * @return a stream of {@link Arguments} where the first element is the value
     *         passed to {@code setAlgorithm} and the second element is the expected
     *         return value from {@code getAlgorithm()}.
     */
    private static Stream<Arguments> algorithmProvider() {
        return Stream.of(// Explicit non‑null algorithm
        Arguments.of("SHA1PRNG", "SHA1PRNG"), // Explicit null clears the field → default should be returned
        Arguments.of(null, SSL.DEFAULT_SECURE_RANDOM_ALGORITHM), // Empty string is a valid non‑null value
        Arguments.of("", ""), // Whitespace-only string
        Arguments.of("   ", "   "), // String containing hyphens and slashes
        Arguments.of("SHA-256/PRNG", "SHA-256/PRNG"), // Very long algorithm name (50 characters)
        Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), // Unicode characters
        Arguments.of("アルゴリズム", "アルゴリズム"), // Literal string "null" (not a Java null reference)
        Arguments.of("null", "null"));
    }

    @Test
    @DisplayName("getAlgorithm() returns default when algorithm is not set")
    void returnsDefaultAlgorithmWhenNull() {
        // Given: a newly constructed SecureRandomFactoryBean (algorithm == null)
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertNotNull(algorithm, "Algorithm should never be null");
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, algorithm, "When no algorithm is set, the default algorithm should be returned");
    }

    @Test
    @DisplayName("getAlgorithm() returns the explicitly set algorithm")
    void returnsExplicitlySetAlgorithm() {
        // Given
        String customAlgorithm = "SHA1PRNG";
        factoryBean.setAlgorithm(customAlgorithm);
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertEquals(customAlgorithm, algorithm, "The algorithm returned should match the value set via setAlgorithm()");
    }

    /**
     * When the {@code algorithm} field has never been set (it is {@code null}),
     * {@code getAlgorithm()} must return the default algorithm defined by
     * {@link SSL#DEFAULT_SECURE_RANDOM_ALGORITHM}.
     */
    @Test
    @DisplayName("getAlgorithm() returns default when algorithm is never set")
    void returnsDefaultAlgorithmWhenNeverSet() {
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertNotNull(algorithm, "Algorithm should never be null");
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, algorithm, "When no algorithm is set, the default algorithm should be returned");
    }

    /**
     * Parameterized test that covers a wide range of values passed to
     * {@link SecureRandomFactoryBean#setAlgorithm(String)} and asserts that
     * {@link SecureRandomFactoryBean#getAlgorithm()} returns the expected result.
     *
     * <p>The test data includes:
     * <ul>
     *   <li>Explicit non‑null values (e.g., {@code "SHA1PRNG"})</li>
     *   <li>Explicit {@code null} (clears the field, should fall back to default)</li>
     *   <li>Empty string, whitespace, special characters, long strings, Unicode,
     *       and the literal string {@code "null"}</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] setAlgorithm({0}) → expected: {1}")
    @MethodSource("algorithmProvider")
    @DisplayName("getAlgorithm() returns the value set via setAlgorithm (including edge cases)")
    void getAlgorithmReturnsSetValue(String inputAlgorithm, String expectedAlgorithm) {
        // Given: set the algorithm (may be null)
        factoryBean.setAlgorithm(inputAlgorithm);
        // When
        String actual = factoryBean.getAlgorithm();
        // Then
        assertEquals(expectedAlgorithm, actual, () -> "After setAlgorithm(" + String.valueOf(inputAlgorithm) + "), getAlgorithm() should return " + expectedAlgorithm);
    }
}
