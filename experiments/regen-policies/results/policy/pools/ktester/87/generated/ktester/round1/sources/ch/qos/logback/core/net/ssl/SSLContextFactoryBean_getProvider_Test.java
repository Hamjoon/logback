package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SSLContextFactoryBean_getProvider_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector in long test suites.
        factoryBean = null;
    }

    /**
     * Supplies the test data for {@link #getProvider_behaviour(String, String, String)}.
     *
     * @return a stream of arguments: description, provider to set (or null), expected result
     */
    private static Stream<Arguments> providerScenarios() {
        return Stream.of(// Case 1: provider never set → null
        Arguments.of("When the provider property has never been set, getProvider() should return null.", null, null), // Case 2: provider set to a non‑empty string
        Arguments.of("After calling setProvider(\"MyProvider\"), getProvider() must return the exact string that was set.", "MyProvider", "MyProvider"), // Case 3: provider set to an empty string
        Arguments.of("When the provider is explicitly set to an empty string, getProvider() should return the empty string (not null).", "", ""));
    }

    @Test
    @DisplayName("getProvider() returns null when provider is not set")
    void getProviderReturnsNullByDefault() {
        // Given: a newly constructed SSLContextFactoryBean (no provider set)
        // When
        String provider = factoryBean.getProvider();
        // Then
        assertNull(provider, "Provider should be null when not configured");
    }

    @Test
    @DisplayName("getProvider() returns the configured provider string")
    void getProviderReturnsConfiguredValue() {
        // Given
        String expectedProvider = "MyCustomProvider";
        factoryBean.setProvider(expectedProvider);
        // When
        String actualProvider = factoryBean.getProvider();
        // Then
        assertEquals(expectedProvider, actualProvider, "Provider getter should return the value that was set via setProvider");
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test cases:
     * <ul>
     *   <li>default (no call to {@code setProvider}) → {@code null}</li>
     *   <li>explicit non‑empty string → same string</li>
     *   <li>explicit empty string → empty string</li>
     * </ul>
     *
     * @param description human‑readable description of the scenario
     * @param providerToSet value passed to {@link SSLContextFactoryBean#setProvider(String)}; may be {@code null}
     * @param expectedResult the value we expect {@link SSLContextFactoryBean#getProvider()} to return
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("providerScenarios")
    @DisplayName("getProvider() returns expected value for various configurations")
    void getProvider_behaviour(String description, String providerToSet, String expectedResult) {
        // Given: a fresh factory bean and (optionally) a provider set
        if (providerToSet != null) {
            factoryBean.setProvider(providerToSet);
        }
        // When: we retrieve the provider
        String actual = factoryBean.getProvider();
        // Then: the result matches the expectation
        assertEquals(expectedResult, actual, () -> "Scenario '" + description + "' failed: expected [" + expectedResult + "] but got [" + actual + "]");
    }
}
