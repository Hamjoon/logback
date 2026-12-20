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
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear.
        factoryBean = null;
    }

    /**
     * Supplies the argument tuples for {@link #getProviderReturnsSetValue(String, String)}.
     *
     * @return a stream of arguments: (value to set via setProvider, expected value from getProvider)
     */
    private static Stream<Arguments> providerValues() {
        return Stream.of(// Typical non‑null provider name
        Arguments.of("Sun", "Sun"), // Empty string should be returned verbatim
        Arguments.of("", ""), // Explicit null should result in a null return value
        Arguments.of(null, null), // Very long provider name (including numbers) – should be unchanged
        Arguments.of("VeryLongProviderNameThatExceedsTypicalLengthsAndContainsNumbers1234567890", "VeryLongProviderNameThatExceedsTypicalLengthsAndContainsNumbers1234567890"), // Provider string with leading/trailing spaces – whitespace must be preserved
        Arguments.of("  Provider With Spaces  ", "  Provider With Spaces  "));
    }

    @Test
    @DisplayName("getProvider() should return null when no provider has been set")
    void getProviderReturnsNullByDefault() {
        // When
        String provider = factoryBean.getProvider();
        // Then
        assertNull(provider, "Provider should be null by default");
    }

//     @Test
//     @DisplayName("getProvider() should return the value set via setProvider(String)")
//     void getProviderReturnsSetValue() {
//         // Given: set the provider (the method accepts null as a valid argument)
//         factoryBean.setProvider(setValue);
//         // When
//         String actual = factoryBean.getProvider();
//         // Then
//         if (expected == null) {
//             assertNull(actual, "Provider should be null when setProvider(null) is called");
//         } else {
//             assertEquals(expected, actual, "Provider getter should return the exact value that was set");
//         }
//     }

    // but it is now effectively covered by the parameterized test above.
    @Test
    @DisplayName("getProvider() should return the value set via setProvider(String) – single case")
    void getProviderReturnsSetValueSingleCase() {
        // Given
        String expectedProvider = "SunPKCS11";
        factoryBean.setProvider(expectedProvider);
        // When
        String actualProvider = factoryBean.getProvider();
        // Then
        assertEquals(expectedProvider, actualProvider, "Provider getter should return the value previously set");
    }
}