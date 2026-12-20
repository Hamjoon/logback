package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SecureRandomFactoryBean_getProvider_Test {

    private SecureRandomFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make the test state explicit.
        factoryBean = null;
    }

    /**
     * Supplies the arguments for {@link #setProviderThenGetProviderReturnsExpected(String, String)}.
     *
     * @return a stream of {@link Arguments} containing (input, expected) pairs.
     */
    private static Stream<Arguments> providerValues() {
        return Stream.of(// JSON case: default (no set) – already covered by providerIsNullByDefault()
        // Regular provider name
        Arguments.of("SunPKCS11", "SunPKCS11"), // Empty string
        Arguments.of("", ""), // Whitespace‑only string (three spaces)
        Arguments.of("   ", "   "), // Explicit null
        Arguments.of(null, null));
    }

    @Test
    void providerIsNullByDefault() {
        // GIVEN a newly constructed SecureRandomFactoryBean (handled in @BeforeEach)
        // WHEN we query the provider
        String provider = factoryBean.getProvider();
        // THEN it should be null because no provider has been set yet
        assertNull(provider, "Provider should be null by default");
    }

    @Test
    void setProviderThenGetProviderReturnsSameValue() {
        // GIVEN a specific provider name
        String expectedProvider = "SUN";
        // WHEN we set the provider
        factoryBean.setProvider(expectedProvider);
        // THEN getProvider should return the value we set
        String actualProvider = factoryBean.getProvider();
        assertEquals(expectedProvider, actualProvider, "getProvider should return the value previously set via setProvider");
    }

    @Test
    void setProviderToEmptyStringIsReturnedAsIs() {
        // GIVEN an empty string as provider
        String expectedProvider = "";
        // WHEN we set the provider to an empty string
        factoryBean.setProvider(expectedProvider);
        // THEN getProvider should return the empty string (no validation performed here)
        String actualProvider = factoryBean.getProvider();
        assertEquals(expectedProvider, actualProvider, "getProvider should return the empty string that was set");
    }

    @Test
    void setProviderToNullResetsProviderToNull() {
        // GIVEN the provider was previously set to a non‑null value
        factoryBean.setProvider("SomeProvider");
        assertNotNull(factoryBean.getProvider(), "Precondition failed: provider should be non‑null");
        // WHEN we set the provider to null
        factoryBean.setProvider(null);
        // THEN getProvider should return null
        assertNull(factoryBean.getProvider(), "Setting provider to null should cause getProvider() to return null");
    }

    /**
     * Parameterized test that covers all JSON‑defined scenarios:
     * <ul>
     *   <li>regular provider name</li>
     *   <li>empty string</li>
     *   <li>whitespace‑only string</li>
     *   <li>explicit {@code null}</li>
     * </ul>
     *
     * @param setValue   value passed to {@link SecureRandomFactoryBean#setProvider(String)}
     * @param expected   the expected result from {@link SecureRandomFactoryBean#getProvider()}
     */
    @ParameterizedTest(name = "setProvider({0}) → getProvider() = {1}")
    @MethodSource("providerValues")
    void setProviderThenGetProviderReturnsExpected(String setValue, String expected) {
        // GIVEN a specific provider value (could be null, empty, whitespace, etc.)
        factoryBean.setProvider(setValue);
        // WHEN we retrieve the provider
        String actual = factoryBean.getProvider();
        // THEN the retrieved value must match the expectation
        assertEquals(expected, actual, () -> "After setProvider(" + String.valueOf(setValue) + "), getProvider() should return " + String.valueOf(expected));
    }
}
