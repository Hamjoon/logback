package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonEscapeUtil_getObligatoryEscapeCode_Test {

    /* --------------------------------------------------------------------- */
    private String originalEscapeCode10;

    private String originalEscapeCode31;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve original values for the indices we will tamper with.
        originalEscapeCode10 = JsonEscapeUtil.ESCAPE_CODES[10];
        originalEscapeCode31 = JsonEscapeUtil.ESCAPE_CODES[31];
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original values so that other tests see the class in its
        // original state.
        JsonEscapeUtil.ESCAPE_CODES[10] = originalEscapeCode10;
        JsonEscapeUtil.ESCAPE_CODES[31] = originalEscapeCode31;
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>The input character (as {@code char}).</li>
     *   <li>The expected return value (may be {@code null}).</li>
     *   <li>A human‑readable description for assertion messages.</li>
     * </ul>
     */
    static Stream<Arguments> provideObligatoryEscapeCodeCases() {
        return Stream.of(// Control character (line feed, code 10) – ESCAPE_CODES[10] = "\n"
        Arguments.of((char) 10, "\\n", "Control character (line feed, code 10) with a pre‑populated escape code in ESCAPE_CODES[10]; method should return that exact string."), // Control character (code 5) – ESCAPE_CODES[5] is left null
        Arguments.of((char) 5, null, "Control character (code 5) where ESCAPE_CODES[5] is left null; method should return null."), // Maximum control character (code 31) – custom value "U31"
        Arguments.of((char) 31, "U31", "Maximum control character (code 31) with ESCAPE_CODES[31] set to a custom value; method must return that value."), // Character just above control range (space, code 32) – not special
        Arguments.of((char) 32, null, "Character just above the control range (space, code 32); not a special case, so method should return null."), // Double‑quote character (0x22)
        Arguments.of((char) 0x22, "\\\"", "Double‑quote character (0x22). Method must return the JSON escape sequence for a quote."), // Backslash character (0x5c)
        Arguments.of((char) 0x5c, "\\/", "Backslash character (0x5c). Method must return the JSON escape sequence defined in the implementation."), // Regular printable character 'A' (code 65)
        Arguments.of((char) 65, null, "Regular printable character 'A' (code 65); not a control or special character, so method should return null."), // High Unicode character (Euro sign, \u20AC)
        Arguments.of('\u20AC', null, "High Unicode character (Euro sign, \\u20AC). Not a control or special character, method should return null."));
    }

    @Test
    void shouldReturnEscapeCodeForControlCharacters() {
        // Verify that every control character (0‑31) returns the pre‑populated
        // entry from JsonEscapeUtil.ESCAPE_CODES.
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            String expected = JsonEscapeUtil.ESCAPE_CODES[c];
            assertNotNull(expected, "ESCAPE_CODES entry for control character " + (int) c + " should not be null");
            assertEquals(expected, JsonEscapeUtil.getObligatoryEscapeCode(c), "Unexpected escape code for control character " + (int) c);
        }
    }

    @Test
    void shouldEscapeDoubleQuote() {
        // '"'
        char doubleQuote = 0x22;
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode(doubleQuote), "Double quote must be escaped as \\\"");
    }

    @Test
    void shouldEscapeBackslash() {
        // '\\'
        char backslash = 0x5c;
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode(backslash), "Backslash must be escaped as \\/");
    }

    @Test
    void shouldReturnNullForNonObligatoryCharacters() {
        // Characters that are not control chars, not '"' and not '\\' must yield null.
        char[] nonEscaped = { // regular printable chars
        'a', // regular printable chars
        'Z', // regular printable chars
        '0', // regular printable chars
        '9', // regular printable chars
        ' ', // regular printable chars
        '~', // regular printable chars
        '\u00A0', // higher Unicode points
        '\u00FF', // higher Unicode points
        '\u1234', // higher Unicode points
        '\uFFFF' };
        for (char c : nonEscaped) {
            assertNull(JsonEscapeUtil.getObligatoryEscapeCode(c), "Character '" + c + "' (U+" + Integer.toHexString(c) + ") should not be escaped");
        }
    }

    /**
     * Parameterized test that directly reflects the JSON‑driven test cases
     * supplied in the task description.
     *
     * <p>For control‑character cases we first set the corresponding entry in
     * {@code ESCAPE_CODES} to the expected value (or leave it {@code null}
     * when the expectation is {@code null}). This mimics the real
     * initialisation that would happen elsewhere in the library.</p>
     */
    @ParameterizedTest(name = "[{index}] c={0} → expected={2}")
    @MethodSource("provideObligatoryEscapeCodeCases")
    void shouldReturnExpectedEscapeCode(char c, String expected, String description) {
        // Arrange: set up ESCAPE_CODES for the two control‑character cases that
        // require a non‑null entry.
        if (c == 10) {
            JsonEscapeUtil.ESCAPE_CODES[10] = "\\n";
        } else if (c == 31) {
            JsonEscapeUtil.ESCAPE_CODES[31] = "U31";
        }
        // Act
        String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
        // Assert
        assertEquals(expected, actual, description);
    }
}