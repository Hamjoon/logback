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
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC and makes the intent explicit.
        factoryBean = null;
    }

    /**
     * Supplies a stream of algorithm strings for the parameterized test.
     */
    private static Stream<Arguments> algorithmProvider() {
        return Stream.of(Arguments.of("MyCustomAlgorithm"), // empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // another typical algorithm name
        Arguments.of("SHA256PRNG"));
    }

    @Test
    void getAlgorithm_returnsDefaultWhenNotSet() {
        // given: a freshly created SecureRandomFactoryBean (algorithm == null)
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, algorithm, "When no algorithm is set, getAlgorithm() should return the default value");
    }

    @Test
    void getAlgorithm_returnsExplicitlySetValue() {
        // given
        String customAlgorithm = "SHA1PRNG";
        factoryBean.setAlgorithm(customAlgorithm);
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(customAlgorithm, algorithm, "When an algorithm is set, getAlgorithm() should return that exact value");
    }

    @Test
    void getAlgorithm_returnsEmptyStringWhenSetEmpty() {
        // given
        factoryBean.setAlgorithm("");
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals("", algorithm, "Setting an empty string should be returned unchanged by getAlgorithm()");
    }

    @Test
    void getAlgorithm_returnsWhitespaceStringWhenSetWhitespace() {
        // given
        String whitespace = "   ";
        factoryBean.setAlgorithm(whitespace);
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(whitespace, algorithm, "Whitespace strings must be returned exactly as set, without trimming");
    }

    @Test
    void getAlgorithm_fallsBackToDefaultAfterResetToNull() {
        // given: set a custom value then reset to null
        factoryBean.setAlgorithm("Custom");
        factoryBean.setAlgorithm(null);
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, algorithm, "After resetting to null, getAlgorithm() should fall back to the default constant");
    }

    @Test
    void getAlgorithm_returnsSameValueOnMultipleCalls() {
        // given
        String stableAlgo = "StableAlgo";
        factoryBean.setAlgorithm(stableAlgo);
        // when
        String firstCall = factoryBean.getAlgorithm();
        String secondCall = factoryBean.getAlgorithm();
        // then
        assertAll(() -> assertEquals(stableAlgo, firstCall, "First call should return the set value"), () -> assertEquals(stableAlgo, secondCall, "Second call should return the same value"));
    }

    @Test
    void getAlgorithm_isImmutableAfterCalls() {
        // given
        String immutableAlgo = "ImmutableAlgo";
        factoryBean.setAlgorithm(immutableAlgo);
        // when
        // first call (no effect expected)
        factoryBean.getAlgorithm();
        // second call
        String afterSecondCall = factoryBean.getAlgorithm();
        // then
        assertEquals(immutableAlgo, afterSecondCall, "Subsequent calls must not modify the stored algorithm value");
    }

    /**
     * Parameterized test that demonstrates the same logic for several
     * distinct input strings (custom, empty, whitespace).  This is
     * complementary to the individual tests above and shows how to
     * reuse test code with JUnit 5's {@code @MethodSource}.
     */
    @ParameterizedTest(name = "[{index}] setAlgorithm(\"{0}\") → getAlgorithm() = \"{0}\"")
    @MethodSource("algorithmProvider")
    void getAlgorithm_returnsProvidedValue(String input) {
        // given
        factoryBean.setAlgorithm(input);
        // when
        String result = factoryBean.getAlgorithm();
        // then
        assertEquals(input, result, "The value returned by getAlgorithm() must match the value set via setAlgorithm()");
    }
}
