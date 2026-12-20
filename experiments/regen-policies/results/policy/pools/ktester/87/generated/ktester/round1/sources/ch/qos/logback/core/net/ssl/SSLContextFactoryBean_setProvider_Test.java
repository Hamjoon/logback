package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setProvider_Test {

    /**
     * Instance under test.
     */
    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new SSLContextFactoryBean();
    }

    /**
     * Supplies the test data for {@link #setProvider_storesValueExactly(String, String)}.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>the provider string to set (may be {@code null})</li>
     *   <li>a human‑readable description of the scenario</li>
     * </ul>
     */
    private static Stream<Arguments> providerValues() {
        return Stream.of(// Typical case: non‑empty, non‑null provider name
        Arguments.of("MyProvider", "Typical non‑empty provider"), // Edge case: empty string – should be stored as‑is
        Arguments.of("", "Empty string provider"), // Null handling – setter should accept null without throwing
        Arguments.of(null, "Null provider"), // Whitespace case – string containing only spaces should be stored unchanged
        Arguments.of("   ", "Whitespace‑only provider"), // Special‑character case – symbols should be preserved
        Arguments.of("Prov!@#$$%^^&*()_+", "Provider with special characters"));
    }

    @Test
    void setProvider_assignsValueCorrectly() {
        // given
        String expectedProvider = "SunJSSE";
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider set via setProvider should be returned by getProvider");
    }

    @Test
    void setProvider_allowsNullValue() {
        // given
        String expectedProvider = null;
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertNull(factoryBean.getProvider(), "Setting a null provider should result in a null value from getProvider");
    }

    /**
     * Parameterized test that exercises {@code setProvider} with a variety of
     * input strings, including null, empty, whitespace‑only and strings that
     * contain special characters.
     *
     * @param provider the value passed to {@code setProvider}
     * @param description a short description of the test case (used only for readability)
     */
    @ParameterizedTest(name = "{index}: setProvider({0}) – {1}")
    @MethodSource("providerValues")
    void setProvider_storesValueExactly(String provider, String description) {
        // when: set the provider
        factoryBean.setProvider(provider);
        // then: getProvider should return the same reference/value
        assertEquals(provider, factoryBean.getProvider(), "After calling setProvider, getProvider() should return the same value");
    }
}