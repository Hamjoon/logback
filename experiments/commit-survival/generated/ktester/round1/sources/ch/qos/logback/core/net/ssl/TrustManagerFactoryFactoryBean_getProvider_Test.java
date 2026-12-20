package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not strictly needed but kept per template
@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_getProvider_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference (helps GC in larger suites)
        factoryBean = null;
    }

    /**
     * Supplies the edge‑case arguments for {@link #getProvider_reflectsSetProviderEdgeCases}.
     *
     * @return a stream of {@link Arguments} where each argument consists of
     *         the input value for {@code setProvider} and the expected result from {@code getProvider}
     */
    private static Stream<Arguments> providerEdgeCases() {
        return Stream.of(// Setting provider explicitly to null should result in null
        Arguments.of(null, null), // Empty string should be returned unchanged
        Arguments.of("", ""), // Whitespace‑only string should be returned unchanged
        Arguments.of("   ", "   "));
    }

    @Test
    void getProvider_returnsNullWhenNotSet() {
        // Given: a newly created TrustManagerFactoryFactoryBean (set up in @BeforeEach)
        // When: the provider is queried without having been set
        String provider = factoryBean.getProvider();
        // Then: the result should be null (default state)
        assertNull(provider, "Provider should be null by default");
    }

    @Test
    void getProvider_returnsValueAfterSet() {
        // Given: a provider name is set on the bean
        String expectedProvider = "MyProvider";
        factoryBean.setProvider(expectedProvider);
        // When: the provider is retrieved
        String actualProvider = factoryBean.getProvider();
        // Then: the retrieved value matches the one that was set
        assertEquals(expectedProvider, actualProvider, "Provider returned by getProvider() should match the value set via setProvider()");
    }

    /**
     * Parameterized test covering edge‑case inputs for {@code setProvider}:
     * <ul>
     *   <li>explicit {@code null}</li>
     *   <li>empty string</li>
     *   <li>whitespace‑only string</li>
     * </ul>
     * The expectation is that {@code getProvider()} returns exactly the same
     * value that was supplied to {@code setProvider()}.
     *
     * @param input    the value passed to {@code setProvider}
     * @param expected the value expected from {@code getProvider}
     */
    @ParameterizedTest(name = "[{index}] setProvider({0}) → getProvider() = {1}")
    @MethodSource("providerEdgeCases")
    void getProvider_reflectsSetProviderEdgeCases(String input, String expected) {
        // Given: set the provider to the supplied edge‑case value (including null)
        factoryBean.setProvider(input);
        // When: retrieve the provider
        String actual = factoryBean.getProvider();
        // Then: the retrieved value should be exactly the expected one
        assertEquals(expected, actual, () -> "After setProvider(" + String.valueOf(input) + "), getProvider() should return " + String.valueOf(expected));
    }
}