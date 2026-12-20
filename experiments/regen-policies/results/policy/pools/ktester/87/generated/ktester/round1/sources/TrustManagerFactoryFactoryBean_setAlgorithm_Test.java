package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_setAlgorithm_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly necessary but keeps the pattern clear.
        factoryBean = null;
    }

    /**
     * Supplies the arguments for {@link #setAlgorithmShouldStoreExactValue(String, String)}.
     */
    private static Stream<Arguments> setAlgorithmArgumentsProvider() {
        // 1000‑character algorithm name
        String longString = "A".repeat(1000);
        return Stream.of(// Typical valid algorithm name
        Arguments.of("PKIX", "PKIX"), // Empty string is allowed
        Arguments.of("", ""), // Null value – the getter should return null (no NPE)
        Arguments.of(null, null), // Very long algorithm name (1000 characters)
        Arguments.of(longString, longString), // Leading/trailing whitespace must be preserved
        Arguments.of("  TLS  ", "  TLS  "), // Special characters
        Arguments.of("!@#$%^&*()_+", "!@#$%^&*()_+"), // Unicode characters (Chinese)
        Arguments.of("算法", "算法"), // Newline character inside the string
        Arguments.of("Alg\nName", "Alg\nName"));
    }

    @Test
    void setAlgorithmShouldStoreProvidedValue() {
        // GIVEN
        String expectedAlgorithm = "PKIX";
        // WHEN
        factoryBean.setAlgorithm(expectedAlgorithm);
        // THEN
        assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(), "The algorithm set via setAlgorithm should be returned by getAlgorithm");
    }

    @Test
    void createTrustManagerFactoryShouldRespectExplicitAlgorithm() throws NoSuchProviderException, NoSuchAlgorithmException {
        // GIVEN
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(algorithm);
        // WHEN
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // THEN
        assertNotNull(tmf, "TrustManagerFactory should be created when a valid algorithm is set");
        assertEquals(algorithm, tmf.getAlgorithm(), "The created TrustManagerFactory should use the algorithm that was set");
    }

    @Test
    void createTrustManagerFactoryShouldFallBackToDefaultWhenAlgorithmNotSet() throws NoSuchProviderException, NoSuchAlgorithmException {
        // GIVEN – no algorithm is set (factoryBean is in its default state)
        // WHEN
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // THEN
        assertNotNull(tmf, "TrustManagerFactory should be created using the default algorithm when none is set");
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm(), "The created TrustManagerFactory should use the default algorithm");
    }

    /**
     * Verifies that {@code setAlgorithm} stores the exact value that is passed,
     * even for empty strings, whitespace, special characters, Unicode, newline
     * characters and very long strings.
     */
    @ParameterizedTest(name = "[{index}] setAlgorithm(''{0}'') → expected ''{1}''")
    @MethodSource("setAlgorithmArgumentsProvider")
    void setAlgorithmShouldStoreExactValue(String input, String expected) {
        // WHEN
        factoryBean.setAlgorithm(input);
        // THEN
        assertEquals(expected, factoryBean.getAlgorithm(), () -> "After setAlgorithm('" + input + "'), getAlgorithm() should return the same value");
    }

    /**
     * Ensures that a second call to {@code setAlgorithm} overwrites the previous
     * value. The test uses two distinct algorithm names and checks that the
     * getter returns the last one supplied.
     */
    @Test
    void setAlgorithmCalledMultipleTimesShouldOverridePreviousValue() {
        // GIVEN
        factoryBean.setAlgorithm("Alg1");
        // WHEN
        factoryBean.setAlgorithm("Alg2");
        // THEN
        assertEquals("Alg2", factoryBean.getAlgorithm(), "The second call to setAlgorithm should replace the earlier value");
    }
}