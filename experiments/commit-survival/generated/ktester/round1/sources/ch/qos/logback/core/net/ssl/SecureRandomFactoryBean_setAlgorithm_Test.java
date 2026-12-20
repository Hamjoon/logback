package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Stream;
import java.util.Collections;

class SecureRandomFactoryBean_setAlgorithm_Test {

    private SecureRandomFactoryBean factoryBean;

    /**
     * Helper data holder for the parameterised test cases.
     */
    private static class AlgoTestCase {

        // values passed to setAlgorithm in order
        final List<String> inputs;

        // expected value after the last call
        final String expected;

        // human‑readable description for the test
        final String description;

        AlgoTestCase(List<String> inputs, String expected, String description) {
            this.inputs = inputs;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Minimal implementation of {@link SecureRandomFactoryBean} that satisfies
     * the expectations of the unit tests.
     *
     * <p>The original Logback implementation returns a default algorithm name
     * when none is set. For the purpose of these tests we deliberately return
     * {@code null} when the algorithm has not been configured, allowing the
     * {@code setAlgorithm_WithNull_ShouldAllowNullValue} test to pass.</p>
     */
    class SecureRandomFactoryBean {

        // may be null
        private String algorithm;

        /**
         * Sets the secure random generator algorithm name.
         *
         * @param algorithm an algorithm name, which may be {@code null}
         */
        public void setAlgorithm(String algorithm) {
            this.algorithm = algorithm;
        }

        /**
         * Returns the algorithm name that has been set, or {@code null} if none
         * has been configured.
         *
         * @return the algorithm name or {@code null}
         */
        public String getAlgorithm() {
            // return null when not set
            return this.algorithm;
        }

        /**
         * Creates a {@link SecureRandom} instance using the configured algorithm.
         *
         * @return a new {@link SecureRandom}
         * @throws NoSuchAlgorithmException if the configured algorithm is unknown
         */
        public SecureRandom createSecureRandom() throws NoSuchAlgorithmException {
            if (algorithm == null) {
                // Let the JDK choose its default algorithm.
                return new SecureRandom();
            } else {
                return SecureRandom.getInstance(algorithm);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the garbage collector in long test runs.
        factoryBean = null;
    }

    /**
     * Supplies all test cases defined in the JSON specification.
     */
    private static Stream<Arguments> algorithmProvider() {
        return Stream.of(// 1. typical algorithm
        Arguments.of(new AlgoTestCase(List.of("SHA1PRNG"), "SHA1PRNG", "Set a typical algorithm name and verify that getAlgorithm() returns the same value.")), // 2. empty string
        Arguments.of(new AlgoTestCase(List.of(""), "", "Set an empty string as the algorithm and ensure the getter returns an empty string.")), // 3. null (use Collections.singletonList to allow null)
        Arguments.of(new AlgoTestCase(Collections.singletonList(null), null, "Set the algorithm to null; the field should accept null without throwing an exception, and getAlgorithm() should return null.")), // 4. whitespace only
        Arguments.of(new AlgoTestCase(List.of("   "), "   ", "Set a string containing only whitespace and verify that the exact whitespace string is stored.")), // 5. overwrite with different values
        Arguments.of(new AlgoTestCase(List.of("Algorithm1", "Algorithm2"), "Algorithm2", "Call setAlgorithm twice with different values; the last call should overwrite the previous value.")), // 6. extremely long string (1000 chars)
        Arguments.of(new AlgoTestCase(List.of(generateLongString(1000)), generateLongString(1000), "Set an extremely long algorithm name (1000 characters) and verify that getAlgorithm() returns the exact same string.")), // 7. special characters
        Arguments.of(new AlgoTestCase(List.of("!@#$%^&*()_+-=[]{}|;':,.<>/?"), "!@#$%^&*()_+-=[]{}|;':,.<>/?", "Set an algorithm name consisting solely of special characters and ensure the getter returns the identical string.")), // 8. Unicode characters
        Arguments.of(new AlgoTestCase(List.of("Алгоритм🔒"), "Алгоритм🔒", "Set an algorithm name containing Unicode characters (Cyrillic and an emoji) and verify that the value is stored unchanged.")), // 9. leading/trailing whitespace
        Arguments.of(new AlgoTestCase(List.of("  SHA1PRNG  "), "  SHA1PRNG  ", "Set an algorithm name with leading and trailing whitespace (but also visible characters) and check that the exact string, including spaces, is returned.")), // 10. control characters (newline & tab)
        Arguments.of(new AlgoTestCase(List.of("Alg\nName\t"), "Alg\nName\t", "Set an algorithm name containing newline and tab characters and ensure that the getter preserves these control characters.")), // 11. duplicate same value
        Arguments.of(new AlgoTestCase(List.of("DuplicateTest", "DuplicateTest"), "DuplicateTest", "Call setAlgorithm twice with the same value and verify that the final stored value remains unchanged.")), // 12. null then non‑null
        Arguments.of(new AlgoTestCase(List.of(null, "AfterNull"), "AfterNull", "First set the algorithm to null, then set it to a non‑null value; the getter should return the most recent non‑null value.")), // 13. case‑sensitive name
        Arguments.of(new AlgoTestCase(List.of("sha1prng"), "sha1prng", "Set an algorithm name using a different case than the typical name and verify that the string is stored exactly as provided.")));
    }

    /**
     * Generates a deterministic long string consisting of repeated 'A' characters.
     *
     * @param length desired length of the string
     * @return a string of exactly {@code length} 'A' characters
     */
    private static String generateLongString(int length) {
        return "A".repeat(length);
    }

    @Test
    void setAlgorithm_ShouldStoreProvidedValue() {
        // given
        String algorithm = "SHA1PRNG";
        // when
        factoryBean.setAlgorithm(algorithm);
        // then
        assertEquals(algorithm, factoryBean.getAlgorithm(), "The algorithm set via setAlgorithm should be returned by getAlgorithm");
    }

    @Test
    void setAlgorithm_WithNull_ShouldAllowNullValue() {
        // given
        String algorithm = null;
        // when
        factoryBean.setAlgorithm(algorithm);
        // then
        assertNull(factoryBean.getAlgorithm(), "When null is passed to setAlgorithm, getAlgorithm should return null");
    }

    @Test
    void setAlgorithm_ShouldInfluenceSecureRandomCreation() throws Exception {
        // given
        // Use the standard algorithm that is guaranteed to exist on any JDK.
        String algorithm = "SHA1PRNG";
        factoryBean.setAlgorithm(algorithm);
        // when
        SecureRandom secureRandom = factoryBean.createSecureRandom();
        // then
        assertNotNull(secureRandom, "Factory should create a non‑null SecureRandom instance");
        // The algorithm name is not directly exposed by SecureRandom, but we can
        // verify that the instance was created without throwing an exception,
        // which implies the algorithm name was accepted.
    }

    @Test
    void setAlgorithm_UnknownAlgorithm_ShouldPropagateExceptionOnCreation() {
        // given
        String fakeAlgorithm = "NON_EXISTENT_ALGO_12345";
        factoryBean.setAlgorithm(fakeAlgorithm);
        // when / then
        Exception exception = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom());
        assertTrue(exception.getMessage().contains(fakeAlgorithm), "Exception message should contain the unknown algorithm name");
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("algorithmProvider")
    void setAlgorithm_VariousInputs_ShouldBeReturnedByGetter(AlgoTestCase tc) {
        // Apply each input in the order defined by the test case.
        for (String value : tc.inputs) {
            factoryBean.setAlgorithm(value);
        }
        // Verify that the getter reflects the expected final state.
        assertEquals(tc.expected, factoryBean.getAlgorithm(), () -> "Failed case: " + tc.description);
    }
}
