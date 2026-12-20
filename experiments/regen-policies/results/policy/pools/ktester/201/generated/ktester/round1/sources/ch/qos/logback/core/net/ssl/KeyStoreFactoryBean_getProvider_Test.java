package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getProvider_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid cross‑test pollution.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        factoryBean = null;
    }

    /**
     * Supplies test data for {@link #getProvider_variousInputs(String, String)}.
     */
    private static Stream<Arguments> providerValues() {
        return Stream.of(// empty string case
        Arguments.of("", ""), // explicit null case
        Arguments.of(null, null), // whitespace string case
        Arguments.of("  ", "  "));
    }

    @Test
    void getProvider_returnsNullWhenNotSet() {
        // given – a newly created factory bean (no provider configured)
        // when
        String provider = factoryBean.getProvider();
        // then
        assertNull(provider, "Provider should be null when not explicitly set");
    }

    @Test
    void getProvider_returnsValueAfterSetProvider() {
        // given
        String expectedProvider = "SUN";
        factoryBean.setProvider(expectedProvider);
        // when
        String actualProvider = factoryBean.getProvider();
        // then
        assertEquals(expectedProvider, actualProvider, "Provider getter should return the value that was set via setProvider");
    }

    /**
     * Parameterized test covering the remaining scenarios from the specification:
     * <ul>
     *   <li>empty string</li>
     *   <li>null value</li>
     *   <li>whitespace string</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setProvider({0}) → expected getProvider() = {1}")
    @MethodSource("providerValues")
    void getProvider_variousInputs(String inputProvider, String expectedProvider) {
        // given – set the provider (may be null, empty or whitespace)
        factoryBean.setProvider(inputProvider);
        // when
        String actualProvider = factoryBean.getProvider();
        // then
        assertEquals(expectedProvider, actualProvider, () -> "After setProvider(\"" + inputProvider + "\"), getProvider() should return \"" + expectedProvider + "\"");
    }
}