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
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SecureRandomFactoryBean_setProvider_Test {

    private SecureRandomFactoryBean factoryBean;

    /**
     * A fake provider name used to verify behavior when the provider does not exist.
     */
    private static final String FAKE_PROVIDER_NAME = "nonexistent-provider-xyz";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no accidental reuse
        factoryBean = null;
    }

    /**
     * Supplies the arguments for {@link #setProviderVariousValues(String, String)}.
     * Each {@link Arguments} consists of the value passed to {@code setProvider}
     * and the expected value returned by {@code getProvider()}.
     */
    private static Stream<Arguments> providerValues() {
        // 1024‑character long string
        String longString = "L".repeat(1024);
        return Stream.of(// typical non‑empty provider name
        Arguments.of("SunPKCS11", "SunPKCS11"), // empty string
        Arguments.of("", ""), // null reference
        Arguments.of(null, null), // whitespace only
        Arguments.of("   ", "   "), // control characters (newline + tab)
        Arguments.of("\n\t", "\n\t"), // provider with leading/trailing spaces (preserved)
        Arguments.of(" SunPKCS11 ", " SunPKCS11 "), // special punctuation characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?", "!@#$%^&*()_+-=[]{}|;':\",.<>/?"), // non‑ASCII Unicode characters
        Arguments.of("提供者", "提供者"), // single‑character provider
        Arguments.of("X", "X"), // literal word "null"
        Arguments.of("null", "null"), // very long provider name (1024 chars)
        Arguments.of(longString, longString));
    }

    /**
     * Verify that {@code setProvider(String)} correctly stores the provider name
     * and that the getter returns the same value.
     */
    @Test
    void setProviderStoresValue() throws NoSuchAlgorithmException {
        // obtain a known provider name from the default SecureRandom implementation
        SecureRandom sr = SecureRandom.getInstance(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM);
        String providerName = sr.getProvider().getName();
        factoryBean.setProvider(providerName);
        assertEquals(providerName, factoryBean.getProvider(), "Provider name should be stored and returned by getProvider()");
    }

    /**
     * When an unknown provider is supplied, {@code createSecureRandom()} should
     * fail with {@link NoSuchProviderException}. This indirectly tests that the
     * value set via {@code setProvider} is used during SecureRandom creation.
     */
    @Test
    void createSecureRandomFailsForUnknownProvider() {
        factoryBean.setProvider(FAKE_PROVIDER_NAME);
        assertEquals(FAKE_PROVIDER_NAME, factoryBean.getProvider(), "The fake provider name should be stored");
        NoSuchProviderException thrown = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Expected createSecureRandom() to throw NoSuchProviderException for an unknown provider");
        assertTrue(thrown.getMessage().contains(FAKE_PROVIDER_NAME), "Exception message should contain the unknown provider name");
    }

    /**
     * Parameterized test that covers a wide range of normal, empty, whitespace,
     * control‑character, special‑character, Unicode and very long provider strings.
     * The expectation for each case is that {@code getProvider()} returns exactly
     * what was passed to {@code setProvider()} (including {@code null}).
     */
    @ParameterizedTest(name = "[{index}] setProvider(''{0}'') → getProvider() == ''{1}''")
    @MethodSource("providerValues")
    void setProviderVariousValues(String input, String expected) {
        factoryBean.setProvider(input);
        assertEquals(expected, factoryBean.getProvider(), () -> "Expected provider to be stored as '" + expected + "'");
    }

    /**
     * Verifies that a second call to {@code setProvider} overwrites the previous
     * value. This test uses two successive calls with different inputs.
     */
    @Test
    void setProviderOverwritesPreviousValue() {
        factoryBean.setProvider("A");
        assertEquals("A", factoryBean.getProvider(), "First assignment should be stored");
        factoryBean.setProvider("B");
        assertEquals("B", factoryBean.getProvider(), "Second assignment should overwrite the first");
    }
}
