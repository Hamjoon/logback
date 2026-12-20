package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SSLContextFactoryBean_setProvider_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current test scenario.
        factoryBean = null;
    }

    /**
     * Supplies the different provider strings described in the JSON test cases.
     */
    private static Stream<Arguments> providerValues() {
        // 10,000‑character string
        String longString = "A".repeat(10_000);
        return Stream.of(// typical non‑null provider
        Arguments.of("MyProvider"), // empty string
        Arguments.of(""), // null value
        Arguments.of((String) null), // whitespace only
        Arguments.of("   "), // leading/trailing whitespace preserved
        Arguments.of("  MyProvider  "), // special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':,.<>/?"), // control characters (newline, tab)
        Arguments.of("Line1\nLine2\tTabbed"), // Unicode characters including emoji
        Arguments.of("Привет🌍"), // extremely long string
        Arguments.of(longString));
    }

    @Test
    void setProvider_shouldStoreGivenString() {
        // given
        String expectedProvider = "MyCustomProvider";
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider set via setProvider should be returned by getProvider");
    }

    @Test
    void setProvider_withNull_shouldStoreNull() {
        // given
        String expectedProvider = null;
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertNull(factoryBean.getProvider(), "When null is supplied to setProvider, getProvider should return null");
    }

    /**
     * Verifies that a variety of provider strings (including null, empty,
     * whitespace, special characters and Unicode) are stored unchanged.
     */
    @ParameterizedTest(name = "{index}: setProvider({0}) → getProvider() = {0}")
    @MethodSource("providerValues")
    void setProvider_shouldStoreVariousValues(String input) {
        // when
        factoryBean.setProvider(input);
        // then
        assertEquals(input, factoryBean.getProvider(), "The provider set via setProvider should be returned unchanged by getProvider");
    }

    /**
     * Ensures that a second call to {@code setProvider} overwrites the previously
     * stored value.
     */
    @Test
    void setProvider_overwritePreviousValue() {
        // first assignment
        factoryBean.setProvider("FirstProvider");
        assertEquals("FirstProvider", factoryBean.getProvider(), "Initial provider should be stored correctly");
        // second assignment overwrites the first one
        factoryBean.setProvider("SecondProvider");
        assertEquals("SecondProvider", factoryBean.getProvider(), "Subsequent call to setProvider should overwrite the previous value");
    }
}
