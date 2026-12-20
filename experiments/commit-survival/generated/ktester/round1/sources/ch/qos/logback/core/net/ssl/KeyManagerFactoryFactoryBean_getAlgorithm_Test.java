package ch.qos.logback.core.net.ssl;

import javax.net.ssl.KeyManagerFactory;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_getAlgorithm_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the test tidy.
        factoryBean = null;
    }

    /**
     * Provides a stream of arguments:
     * <ul>
     *   <li>algorithm to set (may be null, empty, normal, default, long or special)</li>
     *   <li>expected result from {@code getAlgorithm()}</li>
     *   <li>description for readability (used only in test name)</li>
     * </ul>
     */
    private static Stream<Arguments> algorithmProvider() {
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        // > 1000 characters
        String longString = "L".repeat(1500);
        String special = "Alg!@#$$%^&*()";
        return Stream.of(// 1. setAlgorithm(null) -> fallback to default
        Arguments.of(null, defaultAlg, "reset to null should fallback to default"), // 2. setAlgorithm(\"\") -> empty string is returned
        Arguments.of("", "", "empty string should be returned as‑is"), // 3. setAlgorithm(\"MyCustomAlg\") -> custom value returned
        Arguments.of("MyCustomAlg", "MyCustomAlg", "custom non‑empty value"), // 4. setAlgorithm(defaultAlg) -> explicit default value returned (else‑branch)
        Arguments.of(defaultAlg, defaultAlg, "explicit default algorithm should be returned"), // 5. very long string
        Arguments.of(longString, longString, "very long algorithm string should be returned unchanged"), // 6. special characters
        Arguments.of(special, special, "algorithm with special characters should be returned unchanged"));
    }

    @Test
    void shouldReturnDefaultAlgorithmWhenNoneIsSet() {
        // given: a freshly created factory bean (algorithm == null)
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(KeyManagerFactory.getDefaultAlgorithm(), algorithm, "When no algorithm is set, getAlgorithm() should return the JDK default.");
    }

    @Test
    void shouldReturnExplicitlySetAlgorithm() {
        // given
        String explicitAlgorithm = "MyCustomAlgorithm";
        factoryBean.setAlgorithm(explicitAlgorithm);
        // when
        String algorithm = factoryBean.getAlgorithm();
        // then
        assertEquals(explicitAlgorithm, algorithm, "When an algorithm is set, getAlgorithm() should return the configured value.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("algorithmProvider")
    void shouldReturnConfiguredAlgorithmAccordingToSpecification(String toSet, String expected, String _description) {
        // given
        factoryBean.setAlgorithm(toSet);
        // when
        String actual = factoryBean.getAlgorithm();
        // then
        assertEquals(expected, actual, () -> "After setAlgorithm(" + String.valueOf(toSet) + "), getAlgorithm() should return " + expected);
    }

    @Test
    void shouldReturnSameValueOnMultipleInvocationsWhenEmptyString() {
        // given
        factoryBean.setAlgorithm("");
        // when
        String first = factoryBean.getAlgorithm();
        String second = factoryBean.getAlgorithm();
        // then
        assertEquals("", first, "First call should return empty string");
        assertEquals("", second, "Second call should also return empty string");
        assertSame(first, second, "Both returned references should be equal (String literals are interned)");
    }

    @Test
    void shouldReturnSameValueOnMultipleInvocationsWhenCustomAlgorithm() {
        // given
        String custom = "RepeatedAlgorithm";
        factoryBean.setAlgorithm(custom);
        // when
        String first = factoryBean.getAlgorithm();
        String second = factoryBean.getAlgorithm();
        // then
        assertEquals(custom, first, "First call should return the custom algorithm");
        assertEquals(custom, second, "Second call should also return the custom algorithm");
    }

    @Test
    void shouldFallBackToDefaultAfterResettingToNullMultipleTimes() {
        // given: set a custom value, then reset to null
        factoryBean.setAlgorithm("TmpAlg");
        // reset
        factoryBean.setAlgorithm(null);
        // when
        String first = factoryBean.getAlgorithm();
        // call again
        String second = factoryBean.getAlgorithm();
        // then
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals(defaultAlg, first, "After resetting to null, first call should return default");
        assertEquals(defaultAlg, second, "Subsequent calls should continue to return default");
    }
}