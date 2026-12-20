package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_setProvider_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    /**
     * Supplies the diverse set of inputs described in the JSON test cases.
     * Each argument consists of:
     *   1. An array of provider strings to feed to {@code setProvider} sequentially.
     *   2. The expected final value returned by {@code getProvider()}.
     *   3. A human‑readable description used as the test name.
     */
    private static Stream<Arguments> providerCases() {
        return Stream.of(// Typical non‑null provider string
        Arguments.of(new String[] { "SunJSSE" }, "SunJSSE", "Typical non‑null provider string; after calling setProvider the getter should return the same value."), // Provider set to null
        Arguments.of(new String[] { null }, null, "Provider set to null; the getter should return null (no validation is performed)."), // Empty string
        Arguments.of(new String[] { "" }, "", "Empty string as provider; the getter should return the empty string."), // Whitespace only
        Arguments.of(new String[] { "   " }, "   ", "String containing only whitespace; the value should be stored unchanged."), // Mixed alphanumeric with dashes and underscores
        Arguments.of(new String[] { "Provider-With-Dashes_And_Underscores123" }, "Provider-With-Dashes_And_Underscores123", "Provider string with mixed alphanumeric characters, dashes and underscores; should be stored as‑is."), // Unicode characters (Chinese)
        Arguments.of(new String[] { "特殊字符提供者" }, "特殊字符提供者", "Unicode characters (e.g., Chinese) as provider; ensures the field accepts any UTF‑8 string."), // Two successive calls – last one wins
        Arguments.of(new String[] { "A", "B" }, "B", "Calling setProvider twice with different values; the last call should overwrite the previous one."), // Single‑character provider
        Arguments.of(new String[] { "x" }, "x", "Single‑character provider string; verifies that minimal non‑empty strings are handled."), // Variety of punctuation characters
        Arguments.of(new String[] { "p@#$%^&*()_+|~=`{}[]:\";'<>?,./" }, "p@#$%^&*()_+|~=`{}[]:\";'<>?,./", "Provider string containing a variety of special punctuation characters."), // Very long provider string (several hundred characters)
        Arguments.of(new String[] { "Looooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooong" }, "Looooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooong", "Very long provider string (several hundred characters) to ensure no length restrictions are imposed."));
    }

    @Test
    void setProviderShouldStoreProviderName() {
        // GIVEN
        String expectedProvider = "SunJSSE";
        // WHEN
        factoryBean.setProvider(expectedProvider);
        // THEN
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider name retrieved via getProvider() should match the one set.");
    }

    @Test
    void createTrustManagerFactoryUsesExplicitProvider() throws NoSuchAlgorithmException, NoSuchProviderException {
        // GIVEN
        // Obtain a TrustManagerFactory instance using the default algorithm to retrieve a
        // provider that is guaranteed to exist on the current JVM.
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();
        factoryBean.setProvider(providerName);
        // WHEN
        TrustManagerFactory createdFactory = factoryBean.createTrustManagerFactory();
        // THEN
        assertNotNull(createdFactory, "Factory should not be null when a valid provider is supplied.");
        assertEquals(providerName, createdFactory.getProvider().getName(), "The created TrustManagerFactory should be instantiated with the explicitly set provider.");
    }

    @Test
    void createTrustManagerFactoryWithInvalidProviderThrowsException() {
        // GIVEN
        String bogusProvider = "non.existent.provider";
        factoryBean.setProvider(bogusProvider);
        // WHEN / THEN
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Creating a TrustManagerFactory with an unknown provider should throw NoSuchProviderException.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("providerCases")
    void setProviderHandlesVariousInputs(String[] inputs, String expected, String description) {
        // Apply each provider value in the order supplied (simulates multiple calls)
        for (String provider : inputs) {
            factoryBean.setProvider(provider);
        }
        // Verify that the final stored value matches the expectation
        assertEquals(expected, factoryBean.getProvider(), description);
    }
}
