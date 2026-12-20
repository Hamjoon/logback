package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import javax.net.ssl.KeyManagerFactory;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_setAlgorithm_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes the intent explicit.
        factoryBean = null;
    }

    /**
     * Provides a stream of test arguments: each argument consists of the algorithm
     * value to set and the expected value returned by {@code getAlgorithm()}.
     *
     * The cases are derived from the JSON test specification.
     */
    private static Stream<Arguments> algorithmProvider() {
        // a 1000‑character long string (boundary test)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('A');
        }
        String longString = sb.toString();
        return Stream.of(// typical non‑empty name
        Arguments.of("SunX509", "SunX509", "Verify that a typical non‑empty algorithm name is stored correctly."), // empty string
        Arguments.of("", "", "Ensure that an empty string is accepted and stored without alteration."), // null value
        Arguments.of(null, null, "Check that passing null does not throw an exception and the internal field becomes null."), // whitespace preserved
        Arguments.of("  TLS  ", "  TLS  ", "Verify that whitespace surrounding a valid name is stored verbatim and not trimmed."), // mixed case with numbers
        Arguments.of("SHA256withRSA", "SHA256withRSA", "Check that a typical algorithm name containing numbers and mixed case is stored unchanged."), // control characters (tab + newline)
        Arguments.of("\t\n", "\t\n", "Ensure that control characters (tab, newline) are accepted and preserved."), // extremely long string (1000 chars)
        Arguments.of(longString, longString, "Test handling of an extremely long algorithm name (boundary of string length)."), // special characters
        Arguments.of("Alg!@#$%^&*()", "Alg!@#$%^&*()", "Confirm that special characters are not filtered out or cause errors."), // purely numeric string
        Arguments.of("12345", "12345", "Validate that a purely numeric string is accepted as an algorithm identifier."), // unknown algorithm name (no validation expected)
        Arguments.of("UnknownAlgorithmXYZ", "UnknownAlgorithmXYZ", "Ensure that the setter does not validate the algorithm name; even an unknown name is stored."));
    }

    @Test
    void setAlgorithm_ShouldStoreProvidedValue() {
        // GIVEN
        String expectedAlgorithm = "SunX509";
        // WHEN
        factoryBean.setAlgorithm(expectedAlgorithm);
        // THEN
        assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(), "The algorithm set via setAlgorithm should be returned by getAlgorithm.");
    }

    @Test
    void setAlgorithm_WithDefaultAlgorithm_ShouldCreateKeyManagerFactory() throws Exception {
        // GIVEN
        String defaultAlgorithm = KeyManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(defaultAlgorithm);
        // WHEN
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // THEN
        assertNotNull(kmf, "KeyManagerFactory should be created when a valid algorithm is set.");
        assertEquals(defaultAlgorithm, kmf.getAlgorithm(), "The created KeyManagerFactory should use the algorithm that was set.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("algorithmProvider")
    void setAlgorithm_EdgeCases_ShouldBeStoredAsIs(String inputAlgorithm, String expectedAlgorithm, String description) {
        // WHEN
        factoryBean.setAlgorithm(inputAlgorithm);
        // THEN
        assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(), "After setAlgorithm(\"" + inputAlgorithm + "\") the getter should return the same value.");
    }

    /**
     * Specific test for the overwriting behaviour: calling {@code setAlgorithm}
     * twice should replace the previous value with the last one supplied.
     */
    @Test
    void setAlgorithm_MultipleCalls_LastValueWins() {
        // GIVEN
        String first = "FirstValue";
        String second = "SecondValue";
        // WHEN
        factoryBean.setAlgorithm(first);
        factoryBean.setAlgorithm(second);
        // THEN
        assertEquals(second, factoryBean.getAlgorithm(), "After two successive calls the getter should return the value from the second call.");
    }
}