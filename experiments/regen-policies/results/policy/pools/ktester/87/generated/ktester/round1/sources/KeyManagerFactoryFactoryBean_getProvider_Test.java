package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_getProvider_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; helps GC in larger test suites.
        factoryBean = null;
    }

    /**
     * Supplies the edge‑case provider strings defined in the test‑case JSON.
     */
    private static Stream<Arguments> providerValues() {
        return Stream.of(// Empty string case
        Arguments.of("", ""), // Whitespace‑only case (three spaces)
        Arguments.of("   ", "   "), // Very long provider name case
        Arguments.of("VeryLongProviderNameThatExceedsTypicalLengths1234567890", "VeryLongProviderNameThatExceedsTypicalLengths1234567890"));
    }

    @Test
    void getProvider_returnsNullWhenNotSet() {
        // Given: a newly constructed factory bean (no provider configured)
        // When: retrieving the provider
        String provider = factoryBean.getProvider();
        // Then: the result should be null
        assertNull(provider, "Provider should be null when not configured");
    }

    @Test
    void getProvider_returnsValueAfterSet() {
        // Given: a provider name to configure
        String expectedProvider = "SunJSSE";
        factoryBean.setProvider(expectedProvider);
        // When: retrieving the provider
        String actualProvider = factoryBean.getProvider();
        // Then: the retrieved value matches what was set
        assertEquals(expectedProvider, actualProvider, "Provider getter should return the value set via setProvider");
    }

    /**
     * Parameterized test covering edge‑case values for the provider property.
     *
     * The JSON test cases specify:
     * <ul>
     *   <li>empty string</li>
     *   <li>whitespace‑only string</li>
     *   <li>a very long provider name</li>
     * </ul>
     *
     * For each case we set the provider via {@code setProvider} and verify that
     * {@code getProvider} returns exactly the same string (including empty or
     * whitespace content) without alteration.
     */
    @ParameterizedTest(name = "{index}: setProvider(''{0}'') → getProvider() == ''{1}''")
    @MethodSource("providerValues")
    void getProvider_returnsExactValueAfterSet(String input, String expected) {
        // Given: a specific provider value
        factoryBean.setProvider(input);
        // When: retrieving the provider
        String actual = factoryBean.getProvider();
        // Then: the getter returns the exact value that was set
        assertEquals(expected, actual, () -> "Expected provider to be '" + expected + "' but was '" + actual + "'");
    }
}
