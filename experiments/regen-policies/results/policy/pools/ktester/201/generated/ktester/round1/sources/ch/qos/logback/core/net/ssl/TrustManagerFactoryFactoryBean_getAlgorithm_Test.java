package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ssl.TrustManagerFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

// kept for consistency with the template; no mocks are required
@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_getAlgorithm_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the garbage collector and makes the intent clear.
        factoryBean = null;
    }

    private static Stream<Arguments> provideAlgorithmAndExpected() {
        return Stream.of(// null case – expect default algorithm
        Arguments.of(null, TrustManagerFactory.getDefaultAlgorithm()), // empty string
        Arguments.of("", ""), // whitespace
        Arguments.of("  spacedAlgo  ", "  spacedAlgo  "), // Unicode
        Arguments.of("Unicode_Алгоритм_✓", "Unicode_Алгоритм_✓"));
    }

    @Test
    void whenAlgorithmIsNull_returnsDefaultAlgorithm() {
        // Given: a newly constructed bean (algorithm == null)
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertNotNull(algorithm, "Algorithm should never be null");
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), algorithm, "When no algorithm is set, the default algorithm must be returned");
    }

    @Test
    void whenAlgorithmIsSet_returnsThatAlgorithm() {
        // Given
        // any valid algorithm name; PKIX is standard
        String customAlgorithm = "PKIX";
        factoryBean.setAlgorithm(customAlgorithm);
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertEquals(customAlgorithm, algorithm, "The algorithm returned should match the one that was set");
    }

    @Test
    void whenAlgorithmIsEmptyString_returnsEmptyString() {
        // Given
        factoryBean.setAlgorithm("");
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertEquals("", algorithm, "Empty string should be returned unchanged");
    }

    @Test
    void whenAlgorithmIsResetToNull_returnsDefaultAlgorithm() {
        // Given: set a non‑null value first
        factoryBean.setAlgorithm("SomeAlgo");
        // When: reset to null
        factoryBean.setAlgorithm(null);
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), algorithm, "After resetting to null, the default algorithm must be returned");
    }

    @Test
    void whenAlgorithmIsSetToNullInitially_returnsDefaultAlgorithm() {
        // Given: bean is in its initial state and we explicitly call setAlgorithm(null)
        factoryBean.setAlgorithm(null);
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), algorithm, "Calling setAlgorithm(null) on a fresh bean should leave the default algorithm in place");
    }

    @Test
    void whenAlgorithmContainsWhitespace_isReturnedUnchanged() {
        // Given
        String spaced = "  spacedAlgo  ";
        factoryBean.setAlgorithm(spaced);
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertEquals(spaced, algorithm, "Algorithm containing leading/trailing whitespace must be returned exactly as set");
    }

    @Test
    void whenAlgorithmContainsUnicode_isReturnedUnchanged() {
        // Given
        String unicode = "Unicode_Алгоритм_✓";
        factoryBean.setAlgorithm(unicode);
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertEquals(unicode, algorithm, "Unicode characters must be preserved in the returned algorithm");
    }

    @Test
    void whenAlgorithmIsVeryLong_isReturnedUnchanged() {
        // Given: build a string > 1000 characters
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1500; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        factoryBean.setAlgorithm(longString);
        // When
        String algorithm = factoryBean.getAlgorithm();
        // Then
        assertEquals(longString, algorithm, "A very long algorithm string should be returned without truncation");
    }

    @Test
    void whenGetAlgorithmInvokedMultipleTimes_returnsConsistentValue() {
        // Given
        String repeated = "RepeatedDefaultAlgorithm";
        factoryBean.setAlgorithm(repeated);
        // When & Then: call several times and assert the same result each time
        for (int i = 0; i < 5; i++) {
            assertEquals(repeated, factoryBean.getAlgorithm(), "Subsequent calls must consistently return the same algorithm");
        }
    }

    @ParameterizedTest(name = "[{index}] setAlgorithm(\"{0}\") → expected \"{1}\"")
    @MethodSource("provideAlgorithmAndExpected")
    void whenAlgorithmIsSet_variousValues_returnExactValue(String toSet, String expected) {
        // Given
        factoryBean.setAlgorithm(toSet);
        // When
        String actual = factoryBean.getAlgorithm();
        // Then
        assertEquals(expected, actual, "Algorithm should be returned exactly as it was set (including null handling)");
    }
}