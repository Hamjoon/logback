package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SecureRandomFactoryBean_setAlgorithm_Test {

    private SecureRandomFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SecureRandomFactoryBean();
    }

    /**
     * Supplies diverse algorithm values together with the expected value
     * returned by {@link SecureRandomFactoryBean#getAlgorithm()} after the
     * call to {@code setAlgorithm}.
     *
     * <p>The data mirrors the JSON test cases supplied in the task
     * description.</p>
     */
    private static Stream<Arguments> provideAlgorithmValues() {
        // A very long string (several hundred characters) used to test that
        // the bean stores the value without truncation.
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 1024; i++) {
            longBuilder.append('a');
        }
        String veryLongString = longBuilder.toString();
        return Stream.of(// Typical valid algorithm name
        Arguments.of("SHA1PRNG", "SHA1PRNG"), // Empty string should be stored as‑is
        Arguments.of("", ""), // Null argument – the contract allows it, so we expect null back
        Arguments.of(null, null), // Very long string – ensure no length limitation
        Arguments.of(veryLongString, veryLongString), // Simple custom name
        Arguments.of("Alg1", "Alg1"), // Special characters
        Arguments.of("!@#$%^&*()_+", "!@#$%^&*()_+"), // Whitespace only
        Arguments.of("   ", "   "));
    }

    @Test
    void setAlgorithm_shouldUpdateGetter() {
        // GIVEN
        String algorithm = "SHA1PRNG";
        // WHEN
        factoryBean.setAlgorithm(algorithm);
        // THEN
        assertEquals(algorithm, factoryBean.getAlgorithm(), "The getter should return the algorithm that was set");
    }

    @Test
    void createSecureRandom_shouldUseConfiguredAlgorithm() throws NoSuchProviderException, NoSuchAlgorithmException {
        // GIVEN
        // Use the default algorithm defined by Logback's SSL helper to guarantee
        // that the algorithm exists on the platform.
        String algorithm = SSL.DEFAULT_SECURE_RANDOM_ALGORITHM;
        factoryBean.setAlgorithm(algorithm);
        // WHEN
        SecureRandom secureRandom = factoryBean.createSecureRandom();
        // THEN
        assertNotNull(secureRandom, "SecureRandom instance must not be null");
        assertEquals(algorithm, secureRandom.getAlgorithm(), "SecureRandom should be created with the configured algorithm");
    }

    @ParameterizedTest(name = "[{index}] setAlgorithm(''{0}'') → getAlgorithm() = ''{1}''")
    @MethodSource("provideAlgorithmValues")
    void setAlgorithm_singleCall_returnsExpectedValue(String input, String expected) {
        // WHEN
        factoryBean.setAlgorithm(input);
        // THEN
        assertEquals(expected, factoryBean.getAlgorithm(), () -> "Getter should return the same value that was set");
    }

    @Test
    void setAlgorithm_multipleCalls_updatesValue() {
        // First set
        factoryBean.setAlgorithm("Alg1");
        assertEquals("Alg1", factoryBean.getAlgorithm(), "After first set, getter should return 'Alg1'");
        // Second set – should overwrite the previous value
        factoryBean.setAlgorithm("Alg2");
        assertEquals("Alg2", factoryBean.getAlgorithm(), "After second set, getter should return the updated value 'Alg2'");
    }
}
