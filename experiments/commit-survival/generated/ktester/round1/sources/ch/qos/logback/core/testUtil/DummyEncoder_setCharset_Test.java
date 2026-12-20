package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class DummyEncoder_setCharset_Test {

    private DummyEncoder<String> encoder;

    private Charset testCharset;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test.
        encoder = new DummyEncoder<>();
        testCharset = StandardCharsets.UTF_8;
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps GC and isolates tests.
        encoder = null;
        testCharset = null;
    }

    /**
     * Provides standard charset names used in the JSON test group.
     */
    private static Stream<Arguments> standardCharsetsProvider() {
        return Stream.of(Arguments.of("UTF-8"), Arguments.of("ISO-8859-1"), Arguments.of("US-ASCII"));
    }

    /**
     * Provides the custom charset name used in the JSON test group.
     */
    private static Stream<Arguments> customCharsetProvider() {
        return Stream.of(Arguments.of("UTF-16LE"));
    }

    /**
     * Provides data for the “multiple invocations” group.
     */
    private static Stream<Arguments> multipleInvocationsProvider() {
        return Stream.of(// first = UTF-8, second = ISO-8859-1 → expect ISO-8859-1
        Arguments.of("UTF-8", "ISO-8859-1", "ISO-8859-1"), // first = UTF-8, second = UTF-8 → expect UTF-8 (unchanged)
        Arguments.of("UTF-8", "UTF-8", "UTF-8"));
    }

    @Test
    @DisplayName("setCharset should store the provided Charset and make it retrievable via getCharset")
    void testSetCharsetStoresCharset() {
        // Given: a fresh encoder with no charset set (default is null)
        assertNull(encoder.getCharset(), "Initial charset should be null");
        // When: setting a specific charset
        encoder.setCharset(testCharset);
        // Then: getCharset should return the same instance
        assertEquals(testCharset, encoder.getCharset(), "Charset returned by getCharset should match the one set via setCharset");
    }

    @Test
    @DisplayName("setCharset should accept null and reflect it via getCharset")
    void testSetCharsetAcceptsNull() {
        // Given: encoder already has a charset
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        assertNotNull(encoder.getCharset());
        // When: setting charset to null
        encoder.setCharset(null);
        // Then: getCharset should return null
        assertNull(encoder.getCharset(), "Charset should be null after calling setCharset with null");
    }

    /**
     * Test setting of several standard charsets (UTF‑8, ISO‑8859‑1, US‑ASCII).
     */
    @ParameterizedTest(name = "[{index}] setCharset({0})")
    @MethodSource("standardCharsetsProvider")
    @DisplayName("setCharset with standard charsets")
    void testSetCharsetWithStandardCharsets(String charsetName) {
        // Arrange
        Charset expected = Charset.forName(charsetName);
        // Act
        encoder.setCharset(expected);
        // Assert
        assertEquals(expected, encoder.getCharset(), () -> "Charset for " + charsetName + " should be stored and returned by getCharset()");
    }

    /**
     * Test setting of a less‑common/custom charset (UTF‑16LE).
     */
    @ParameterizedTest(name = "[{index}] setCharset({0})")
    @MethodSource("customCharsetProvider")
    @DisplayName("setCharset with custom charset")
    void testSetCharsetWithCustomCharset(String charsetName) {
        // Arrange
        Charset expected = Charset.forName(charsetName);
        // Act
        encoder.setCharset(expected);
        // Assert
        assertEquals(expected, encoder.getCharset(), () -> "Custom charset " + charsetName + " should be stored and returned by getCharset()");
    }

    /**
     * Test that passing {@code null} does not throw and results in a {@code null}
     * charset inside the encoder.
     */
    @Test
    @DisplayName("setCharset with null argument")
    void testSetCharsetWithNull() {
        // Act
        encoder.setCharset(null);
        // Assert
        assertNull(encoder.getCharset(), "After setting null, getCharset() must return null");
    }

    /**
     * Test multiple successive invocations of {@code setCharset}.
     *
     * The first argument is the charset used in the first call,
     * the second argument is the charset used in the second call,
     * and the third argument is the expected charset after the second call.
     */
    @ParameterizedTest(name = "[{index}] setCharset({0}) then setCharset({1}) → expect {2}")
    @MethodSource("multipleInvocationsProvider")
    @DisplayName("setCharset multiple invocations")
    void testSetCharsetMultipleInvocations(String first, String second, String expected) {
        // Arrange
        Charset firstCs = Charset.forName(first);
        Charset secondCs = Charset.forName(second);
        Charset expectedCs = Charset.forName(expected);
        // Act
        encoder.setCharset(firstCs);
        encoder.setCharset(secondCs);
        // Assert
        assertEquals(expectedCs, encoder.getCharset(), () -> "After two calls, the charset should be " + expected);
    }
}
