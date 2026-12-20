package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import java.util.List;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Token_getValue_Test {

    /**
     * Shared test data that can be reused across test methods.
     */
    private static final String SAMPLE_VALUE = "sampleValue";

    private static final List<String> SAMPLE_OPTIONS = Collections.singletonList("opt");

    /* --------------------------------------------------------------------- */
    private static Token createToken(Integer type, String value) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (value == null) {
            // use the type‑only constructor
            return new Token(type);
        } else {
            // use the (type, value) constructor
            return new Token(type, value);
        }
    }

    private static Stream<Arguments> provideNormalTokenValues() {
        return Stream.of(// SIMPLE_KEYWORD with non‑null value
        Arguments.of("A Token constructed with a non‑null value should return that exact value via getValue().", Token.SIMPLE_KEYWORD, "username", "username"), // LITERAL with empty string
        Arguments.of("An empty string value must be returned unchanged.", Token.LITERAL, "", ""), // FORMAT_MODIFIER with null value
        Arguments.of("When a Token is constructed with a null value, getValue() should return null.", Token.FORMAT_MODIFIER, null, null));
    }

    private static Stream<Arguments> provideTypeOnlyTokens() {
        return Stream.of(Arguments.of("Tokens created via the type‑only constructor do not set a value; getValue() must return null.", Token.RIGHT_PARENTHESIS, null), Arguments.of("Same as above for the PERCENT token.", Token.PERCENT, null));
    }

    private static Stream<Arguments> provideVariousTypesWithValues() {
        return Stream.of(Arguments.of(Token.COMPOSITE_KEYWORD, "COMPOSITE", "COMPOSITE", "A COMPOSITE_KEYWORD token with a non‑null value should return that exact value."), Arguments.of(Token.OPTION, "opt1,opt2", "opt1,opt2", "An OPTION token should return the comma‑separated option string it was constructed with."), Arguments.of(Token.LITERAL, "Hello, World!", "Hello, World!", "A LITERAL token containing typical text should return that text unchanged."), Arguments.of(Token.FORMAT_MODIFIER, "0.2", "0.2", "A FORMAT_MODIFIER token with a numeric‑looking string should return the exact string."), Arguments.of(Token.SIMPLE_KEYWORD, "", "", "A SIMPLE_KEYWORD token constructed with an empty string should return an empty string."));
    }

    private static Stream<Arguments> provideOtherTypeOnlyTokens() {
        return Stream.of(Arguments.of("Tokens created with the type‑only constructor for CURLY_LEFT have no value; getValue() must return null.", Token.CURLY_LEFT), Arguments.of("Tokens created with the type‑only constructor for CURLY_RIGHT have no value; getValue() must return null.", Token.CURLY_RIGHT), Arguments.of("A MINUS token built via the type‑only constructor should have a null value.", Token.MINUS), Arguments.of("A DOT token built via the type‑only constructor should have a null value.", Token.DOT), Arguments.of("A newly created EOF token (not the static EOF_TOKEN) using the type‑only constructor should return null.", Token.EOF));
    }

    private static Stream<Arguments> provideSpecialCharTokens() {
        return Stream.of(Arguments.of("A LITERAL token containing Unicode characters should return the exact Unicode string.", "こんにちは", "こんにちは"), Arguments.of("A LITERAL token with an embedded newline character should preserve the newline in the returned value.", "line1\nline2", "line1\nline2"), Arguments.of("A token whose value is the literal string \"null\" must return the string, not a null reference.", "null", "null"));
    }

    @Test
    @DisplayName("getValue() returns the value passed to the (type, value) constructor")
    void getValue_WithExplicitValue() {
        // given
        Token token = new Token(Token.LITERAL, SAMPLE_VALUE);
        // when
        String actual = token.getValue();
        // then
        assertEquals(SAMPLE_VALUE, actual, "Token.getValue() should return the value supplied to the constructor");
    }

    @Test
    @DisplayName("getValue() returns null when constructed with only a type")
    void getValue_WithNoValueProvided() {
        // given
        Token token = new Token(Token.PERCENT);
        // when
        String actual = token.getValue();
        // then
        assertNull(actual, "Token.getValue() should be null when no value was supplied in the constructor");
    }

    @Test
    @DisplayName("getValue() returns the value when constructed with type, value and options list")
    void getValue_WithValueAndOptions() {
        // given
        Token token = new Token(Token.OPTION, SAMPLE_VALUE, SAMPLE_OPTIONS);
        // when
        String actual = token.getValue();
        // then
        assertEquals(SAMPLE_VALUE, actual, "Token.getValue() should return the value even when an options list is present");
    }

    @Test
    @DisplayName("getValue() returns null when constructed with type and options list only")
    void getValue_WithOnlyOptionsList() {
        // given
        Token token = new Token(Token.OPTION, SAMPLE_OPTIONS);
        // when
        String actual = token.getValue();
        // then
        assertNull(actual, "Token.getValue() should be null when only an options list is supplied");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalTokenValues")
    @DisplayName("Value Retrieval - Normal Tokens")
    void getValue_NormalTokens(String description, int type, String value, String expected) {
        Token token = createToken(type, value);
        String actual = token.getValue();
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTypeOnlyTokens")
    @DisplayName("Value Retrieval - Tokens Created with Type‑Only Constructor")
    void getValue_TypeOnlyTokens(String description, int type, String expected) {
        Token token = new Token(type);
        String actual = token.getValue();
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Static Token Instances - EOF_TOKEN")
    void getValue_EOF_TOKEN() {
        assertEquals("EOF", Token.EOF_TOKEN.getValue(), "The predefined EOF_TOKEN holds the literal string \"EOF\"; getValue() should return it.");
    }

    @Test
    @DisplayName("Static Token Instances - RIGHT_PARENTHESIS_TOKEN")
    void getValue_RIGHT_PARENTHESIS_TOKEN() {
        assertNull(Token.RIGHT_PARENTHESIS_TOKEN.getValue(), "RIGHT_PARENTHESIS_TOKEN is created with the type‑only constructor, so its value is null.");
    }

    @Test
    @DisplayName("Static Token Instances - BARE_COMPOSITE_KEYWORD_TOKEN")
    void getValue_BARE_COMPOSITE_KEYWORD_TOKEN() {
        assertEquals("BARE", Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue(), "BARE_COMPOSITE_KEYWORD_TOKEN is created with a value \"BARE\"; getValue() must return that string.");
    }

    @Test
    @DisplayName("Static Token Instances - PERCENT_TOKEN")
    void getValue_PERCENT_TOKEN() {
        assertNull(Token.PERCENT_TOKEN.getValue(), "PERCENT_TOKEN is created with the type‑only constructor; its value should be null.");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideVariousTypesWithValues")
    @DisplayName("Value Retrieval - Various Types with Non‑Null Values")
    void getValue_VariousTypes(int type, String value, String expected, String description) {
        Token token = new Token(type, value);
        String actual = token.getValue();
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideOtherTypeOnlyTokens")
    @DisplayName("Value Retrieval - Type‑Only Constructor for Other Types")
    void getValue_OtherTypeOnlyTokens(String description, int type) {
        Token token = new Token(type);
        assertNull(token.getValue(), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Value Retrieval - Repeated Calls Consistency")
    void getValue_RepeatedCalls() {
        Token token = new Token(Token.SIMPLE_KEYWORD, "repeat");
        String first = token.getValue();
        String second = token.getValue();
        assertEquals("repeat", first, "First call should return the expected value.");
        assertEquals("repeat", second, "Second call should return the same value as the first call.");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSpecialCharTokens")
    @DisplayName("Value Retrieval - Special Characters and Unicode")
    void getValue_SpecialCharacters(String description, String value, String expected) {
        Token token = new Token(Token.LITERAL, value);
        String actual = token.getValue();
        assertEquals(expected, actual, description);
    }
}
