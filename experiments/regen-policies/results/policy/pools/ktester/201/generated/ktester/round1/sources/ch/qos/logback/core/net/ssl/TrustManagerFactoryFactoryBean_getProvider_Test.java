package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class TrustManagerFactoryFactoryBean_getProvider_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear.
        factoryBean = null;
    }

    /**
     * Supplies test data for {@link #getProvider_afterSetProvider(String, String)}.
     *
     * @return a stream of arguments: (value to set, expected value from getter)
     */
    private static Stream<Arguments> providerValues() {
        return Stream.of(// Empty string case
        Arguments.of("", ""), // Explicit null case
        Arguments.of(null, null), // Additional non‑empty case (duplicate of earlier test for completeness)
        Arguments.of("MyCustomProvider", "MyCustomProvider"));
    }

    @Test
    void getProvider_returnsNullWhenNotSet() {
        // Given: a newly created factory bean (no provider configured)
        // When: the provider is retrieved
        String provider = factoryBean.getProvider();
        // Then: it should be null
        assertNull(provider, "Provider should be null by default");
    }

    @Test
    void getProvider_returnsValueAfterSetProvider() {
        // Given: a provider name is set
        String expectedProvider = "MyTestProvider";
        factoryBean.setProvider(expectedProvider);
        // When: the provider is retrieved
        String actualProvider = factoryBean.getProvider();
        // Then: it should match the value that was set
        assertEquals(expectedProvider, actualProvider, "Provider getter should return the value set via setProvider");
    }

    /**
     * Parameterized test covering the remaining scenarios:
     * <ul>
     *   <li>empty string</li>
     *   <li>explicit null</li>
     *   <li>non‑empty custom string (re‑tested for completeness)</li>
     * </ul>
     *
     * @param setValue the value passed to {@code setProvider}
     * @param expected the expected result from {@code getProvider}
     */
    @ParameterizedTest(name = "[{index}] setProvider({0}) → expected getProvider() = {1}")
    @MethodSource("providerValues")
    void getProvider_afterSetProvider(String setValue, String expected) {
        // When: setProvider is called with the supplied value
        factoryBean.setProvider(setValue);
        // Then: getProvider should reflect the exact value (including null or empty)
        if (expected == null) {
            assertNull(factoryBean.getProvider(), "Provider should be null when setProvider(null) is invoked");
        } else {
            assertEquals(expected, factoryBean.getProvider(), "Provider getter should return the exact value supplied to setProvider");
        }
    }
}
