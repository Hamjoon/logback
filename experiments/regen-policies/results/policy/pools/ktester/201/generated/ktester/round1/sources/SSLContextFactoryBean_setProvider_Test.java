package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SSLContextFactoryBean_setProvider_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the garbage collector and makes
        // the test intent clear.
        factoryBean = null;
    }

    /**
     * Supplies test data for {@link #setProvider_singleCall_shouldStoreValue}.
     *
     * Each entry consists of the input value and the expected value returned by {@code getProvider}.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> singleProviderValues() {
        return Stream.of(// null
        org.junit.jupiter.params.provider.Arguments.of(null, null), // empty string
        org.junit.jupiter.params.provider.Arguments.of("", ""), // typical provider name
        org.junit.jupiter.params.provider.Arguments.of("SunJSSE", "SunJSSE"), // whitespace‑only string
        org.junit.jupiter.params.provider.Arguments.of("   ", "   "), // simple non‑null name
        org.junit.jupiter.params.provider.Arguments.of("ProviderA", "ProviderA"), // control characters (newline and tab)
        org.junit.jupiter.params.provider.Arguments.of("Line1\nLine2\tTabbed", "Line1\nLine2\tTabbed"), // punctuation and symbols
        org.junit.jupiter.params.provider.Arguments.of("!@#$%^&*()_+|~=`{}[]:\";'<>?,./", "!@#$%^&*()_+|~=`{}[]:\";'<>?,./"), // Unicode characters from different scripts
        org.junit.jupiter.params.provider.Arguments.of("提供者-テスト-테스트", "提供者-テスト-테스트"), // leading and trailing spaces (preserved)
        org.junit.jupiter.params.provider.Arguments.of("  ProviderX  ", "  ProviderX  "));
    }

    @Test
    void setProvider_withNonNullValue_shouldBeRetrievable() {
        // given
        String expectedProvider = "SunJSSE";
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider set via setProvider should be returned by getProvider");
    }

    @Test
    void setProvider_withNullValue_shouldReturnNull() {
        // given
        String expectedProvider = null;
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertNull(factoryBean.getProvider(), "When setProvider is called with null, getProvider should return null");
    }

    /**
     * Parameterized test covering single‑call scenarios.
     *
     * @param input    the value passed to {@code setProvider}
     * @param expected the expected result from {@code getProvider}
     */
    @ParameterizedTest
    @MethodSource("singleProviderValues")
    void setProvider_singleCall_shouldStoreValue(String input, String expected) {
        // when
        factoryBean.setProvider(input);
        // then
        if (expected == null) {
            assertNull(factoryBean.getProvider(), "When setProvider is called with null, getProvider should return null");
        } else {
            assertEquals(expected, factoryBean.getProvider(), "The provider set via setProvider should be returned by getProvider");
        }
    }

    /**
     * Tests that a second call overwrites the previous value.
     */
    @Test
    void setProvider_multipleCalls_shouldOverwritePreviousValue() {
        // given
        factoryBean.setProvider("ProviderA");
        // when
        factoryBean.setProvider("ProviderB");
        // then
        assertEquals("ProviderB", factoryBean.getProvider(), "After the second call, getProvider() should return the latest value");
    }

    /**
     * Tests that a later null overwrites a previously set non‑null value.
     */
    @Test
    void setProvider_overwriteWithNull_shouldResultInNull() {
        // given
        factoryBean.setProvider("ProviderA");
        // when
        factoryBean.setProvider(null);
        // then
        assertNull(factoryBean.getProvider(), "A later null should overwrite any previous non‑null provider");
    }

    /**
     * Tests that the provider field can store and retrieve a very long string
     * (e.g., >5000 characters) without truncation or errors.
     */
    @Test
    void setProvider_veryLongString_shouldStoreAndRetrieveCorrectly() {
        // given: generate a long string of 6000 'A' characters
        StringBuilder sb = new StringBuilder(6000);
        for (int i = 0; i < 6000; i++) {
            sb.append('A');
        }
        String longProvider = sb.toString();
        // when
        factoryBean.setProvider(longProvider);
        // then
        assertEquals(longProvider, factoryBean.getProvider(), "The very long provider string should be stored and retrieved unchanged");
    }
}
