package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SecureRandomFactoryBean_setAlgorithm_Test {

    private SecureRandomFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh factory bean instance.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        factoryBean = null;
    }

    /**
     * Supplies the diverse algorithm strings required for the parameterised test.
     */
    private static Stream<Arguments> provideAlgorithmValues() {
        return Stream.of(// Standard valid algorithm
        arguments("SHA1PRNG"), // Empty string
        arguments(""), // Null value
        arguments((String) null), // Whitespace‑only string
        arguments("   "), // Very long algorithm name
        arguments("VeryLongAlgorithmNameThatExceedsTypicalLengthsAndContainsNumbers1234567890"), // Leading and trailing whitespace
        arguments("   SHA1PRNG   "), // Newline character at the end
        arguments("SHA1PRNG\n"), // Tab character at the end
        arguments("SHA1PRNG\t"), // Special characters
        arguments("Alg@#%&*!"), // Numeric‑only string
        arguments("123456"), // Mixed case
        arguments("MixedCASEalgorithm"), // Unicode (Japanese) characters
        arguments("アルゴリズム"), // String containing a null character (embedded)
        arguments("\u0000"), // Carriage‑return + newline sequence
        arguments("SHA1PRNG\r\n"), // Zero‑width space character
        arguments("SHA1PRNG\u200B"));
    }

    /**
     * Verify that {@code setAlgorithm} stores the supplied value and that the
     * generated {@link SecureRandom} instance uses the same algorithm.
     */
    @Test
    void testSetAlgorithm_usesSuppliedAlgorithm() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        String expectedAlgorithm = "SHA1PRNG";
        // when
        factoryBean.setAlgorithm(expectedAlgorithm);
        SecureRandom secureRandom = factoryBean.createSecureRandom();
        // then
        assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(), "The getter should return the algorithm set via setAlgorithm");
        assertNotNull(secureRandom, "createSecureRandom() must not return null");
        assertEquals(expectedAlgorithm, secureRandom.getAlgorithm(), "SecureRandom instance should be created with the algorithm supplied to setAlgorithm");
    }

    /**
     * Verify that calling {@code setAlgorithm} with {@code null} does not break
     * the factory – it should fall back to the default algorithm.
     */
    @Test
    void testSetAlgorithm_NullFallsBackToDefault() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        factoryBean.setAlgorithm(null);
        // when
        SecureRandom secureRandom = factoryBean.createSecureRandom();
        // then
        // The getter may return null (implementation detail) but the created instance
        // must be valid and use the default algorithm defined by SSL.DEFAULT_SECURE_RANDOM_ALGORITHM.
        assertNotNull(secureRandom, "SecureRandom should be created even when algorithm is null");
        // The default algorithm name is defined in SSL.DEFAULT_SECURE_RANDOM_ALGORITHM.
        // We compare against that constant to ensure fallback behaviour.
        assertEquals(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, secureRandom.getAlgorithm(), "When algorithm is null the factory should use the default algorithm");
    }

    /**
     * Verify that an unknown algorithm triggers the expected exception.
     * This mirrors the behaviour already exercised in the main test suite,
     * but is kept here for completeness relative to the {@code setAlgorithm}
     * method.
     */
    @Test
    void testSetAlgorithm_UnknownAlgorithmThrows() {
        // given
        String fakeAlgorithm = "FAKE_ALGORITHM";
        factoryBean.setAlgorithm(fakeAlgorithm);
        // when / then
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Creating a SecureRandom with an unknown algorithm should throw NoSuchAlgorithmException");
    }

    /**
     * Parameterised test that verifies {@code setAlgorithm} accepts a wide range
     * of string values (including empty, whitespace, special characters, Unicode,
     * control characters, etc.) and that {@link SecureRandomFactoryBean#getAlgorithm()}
     * returns exactly the same value that was set.
     *
     * The test data originates from the JSON test case specification.
     */
    @ParameterizedTest(name = "[{index}] setAlgorithm({0}) → getAlgorithm() returns same")
    @MethodSource("provideAlgorithmValues")
    void testSetAlgorithm_VariousInputs(String algorithm) {
        // when
        factoryBean.setAlgorithm(algorithm);
        // then
        assertEquals(algorithm, factoryBean.getAlgorithm(), () -> "Getter should return the exact value passed to setAlgorithm; value was: " + String.valueOf(algorithm));
    }
}
