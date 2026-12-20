package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class KeyManagerFactoryFactoryBean_getProvider_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and isolates tests
        factoryBean = null;
    }

    /**
     * Supplies the different provider values used in the parameterized test above.
     */
    private static Stream<Arguments> providerValues() {
        return Stream.of(// Normal non‑empty provider
        Arguments.of("BC", "BC"), // Empty string – should be returned as‑is (not converted to null)
        Arguments.of("", ""), // Explicit null – should result in a null return value
        Arguments.of(null, null));
    }

    @Test
    void providerShouldBeNullByDefault() {
        // given – a newly instantiated bean (handled in @BeforeEach)
        // when
        String provider = factoryBean.getProvider();
        // then
        assertNull(provider, "Provider should be null when not explicitly set");
    }

    @Test
    void setProviderShouldBeReturnedByGetProvider() {
        // given
        String expectedProvider = "SunJSSE";
        // when
        factoryBean.setProvider(expectedProvider);
        String actualProvider = factoryBean.getProvider();
        // then
        assertEquals(expectedProvider, actualProvider, "getProvider() should return the value previously set via setProvider()");
    }

    /**
     * Parameterized test that verifies {@code setProvider(..)} followed by {@code getProvider()}
     * returns exactly the value that was set – including empty string and {@code null}.
     *
     * The test data mirrors the JSON test cases:
     *   - setProvider("BC")   → "BC"
     *   - setProvider("")     → ""
     *   - setProvider(null)   → null
     */
    @ParameterizedTest(name = "setProvider({0}) => getProvider() = {1}")
    @MethodSource("providerValues")
    void setProviderVariousValuesShouldBeReturnedByGetProvider(String setValue, String expected) {
        // when
        factoryBean.setProvider(setValue);
        String actual = factoryBean.getProvider();
        // then
        assertEquals(expected, actual, () -> "After setProvider(" + String.valueOf(setValue) + "), getProvider() should return " + String.valueOf(expected));
    }
}
