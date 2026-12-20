package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.security.SecureRandom;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class SecureRandomFactoryBean_setProvider_Test {

    private SecureRandomFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        factoryBean = null;
    }

    /**
     * Supplies the simple test cases extracted from the JSON description.
     */
    private static Stream<Arguments> simpleProviderProvider() {
        return Stream.of(// typical non‑empty provider name
        Arguments.of("SunPKCS11", "SunPKCS11"), // empty string (no validation performed)
        Arguments.of("", ""), // null provider (setter should accept null)
        Arguments.of(null, null), // provider with leading/trailing whitespace – stored unchanged
        Arguments.of("  MyProvider  ", "  MyProvider  "));
    }

    @Test
    void givenValidProvider_whenSetProvider_thenProviderIsStored()throws Exception {
        // given – obtain a provider that is guaranteed to exist on the platform
        String expectedProvider = SecureRandom.getInstance(SSL.DEFAULT_SECURE_RANDOM_ALGORITHM).getProvider().getName();
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider name should be stored and returned by getProvider()");
    }

    @Test
    void givenNullProvider_whenSetProvider_thenProviderIsNull() {
        // given
        String nullProvider = null;
        // when
        factoryBean.setProvider(nullProvider);
        // then
        assertNull(factoryBean.getProvider(), "Setting a null provider should result in a null value from getProvider()");
    }

    @Test
    void givenUnknownProvider_whenCreateSecureRandom_thenThrowsNoSuchProviderException() throws NoSuchAlgorithmException {
        // given
        String fakeProvider = "FAKE_PROVIDER";
        factoryBean.setProvider(fakeProvider);
        // when / then
        NoSuchProviderException thrown = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Creating a SecureRandom with an unknown provider must throw NoSuchProviderException");
        assertTrue(thrown.getMessage().contains(fakeProvider), "Exception message should contain the unknown provider name");
    }

    /**
     * Verifies that {@code setProvider(String)} stores the exact value that
     * is supplied, regardless of its content (typical name, empty string,
     * {@code null}, or whitespace‑padded string).
     *
     * @param input    the value passed to {@code setProvider}
     * @param expected the value that {@code getProvider()} should return
     */
    @ParameterizedTest(name = "[{index}] setProvider(''{0}'') → expected ''{1}''")
    @MethodSource("simpleProviderProvider")
    void givenProvider_whenSetProvider_thenGetterReturnsSameValue(String input, String expected) {
        // when
        factoryBean.setProvider(input);
        // then
        assertEquals(expected, factoryBean.getProvider(), "Getter should return the exact value that was set");
    }

    /**
     * Ensures that a second call to {@code setProvider} overwrites the first
     * value. The JSON test case supplies two successive calls; the final
     * value must be the one returned by {@code getProvider()}.
     */
    @Test
    void givenTwoSequentialProviders_whenSetProviderTwice_thenSecondValueIsStored() {
        // first call
        factoryBean.setProvider("ProviderA");
        // second call – should overwrite the previous value
        factoryBean.setProvider("ProviderB");
        assertEquals("ProviderB", factoryBean.getProvider(), "The second call to setProvider should replace the first value");
    }
}