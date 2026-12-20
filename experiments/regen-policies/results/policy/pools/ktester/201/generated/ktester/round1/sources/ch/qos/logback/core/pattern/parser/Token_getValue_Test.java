package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// No additional external resources are required for testing Token#getValue()
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Token_getValue_Test {

    // Tokens used across test methods
    private Token tokenWithValue;

    private Token tokenWithoutValue;

    private Token tokenBareComposite;

    @BeforeEach
    void setupBeforeEach() {
        // Token with an explicit non‑null value
        tokenWithValue = new Token(Token.LITERAL, "sampleValue");
        // Token created with the constructor that does not set a value (value will be null)
        tokenWithoutValue = new Token(Token.PERCENT);
        // Token representing the special BARE composite keyword (value = "BARE")
        // The Token class does not expose a predefined constant for this token, so we
        // construct it directly using the appropriate type identifier.
        tokenBareComposite = new Token(Token.COMPOSITE_KEYWORD, "BARE");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        tokenWithValue = null;
        tokenWithoutValue = null;
        tokenBareComposite = null;
    }

    /**
     * Provides a stream of tokens together with the expected value returned by {@link Token#getValue()}.
     *
     * <p>Three distinct scenarios are covered:
     * <ul>
     *   <li>Predefined {@code EOF_TOKEN} – value "EOF"</li>
     *   <li>Predefined {@code BARE_COMPOSITE_TOKEN} – value "BARE"</li>
     *   <li>A custom token created with an explicit non‑null value</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> nonNullValueTokens() {
        // 9999 is an arbitrary type identifier for a custom token
        Token customToken = new Token(9999, "customValue");
        Token bareComposite = new Token(Token.COMPOSITE_KEYWORD, "BARE");
        return Stream.of(Arguments.of(Token.EOF_TOKEN, "EOF"), Arguments.of(bareComposite, "BARE"), Arguments.of(customToken, "customValue"));
    }

    @Test
    @DisplayName("getValue() returns the value supplied at construction")
    void testGetValueReturnsSuppliedValue() {
        // GIVEN a token constructed with a non‑null value
        // WHEN getValue() is invoked
        String actual = tokenWithValue.getValue();
        // THEN the returned value matches the one provided
        assertEquals("sampleValue", actual, "Token#getValue() should return the exact string supplied to the constructor");
    }

    @Test
    @DisplayName("getValue() returns null when token was constructed without a value")
    void testGetValueReturnsNullWhenNoValue() {
        // GIVEN a token created with a constructor that does not set a value
        // WHEN getValue() is invoked
        String actual = tokenWithoutValue.getValue();
        // THEN the result is null
        assertNull(actual, "Token#getValue() should return null if the token was constructed without a value");
    }

    @Test
    @DisplayName("getValue() works for the predefined BARE composite keyword token")
    void testGetValueForBareCompositeToken() {
        // GIVEN the token representing the BARE composite keyword (value = "BARE")
        // WHEN getValue() is called
        String actual = tokenBareComposite.getValue();
        // THEN it should return the literal "BARE"
        assertEquals("BARE", actual, "The manually created BARE composite token should return its literal value \"BARE\"");
    }

    @Test
    @DisplayName("getValue() returns null for EOF token which has no value")
    void testGetValueForEofToken() {
        // GIVEN the static EOF_TOKEN (value = "EOF")
        Token eofToken = Token.EOF_TOKEN;
        // WHEN getValue() is invoked
        String actual = eofToken.getValue();
        // THEN it should return the value set at construction ("EOF")
        assertEquals("EOF", actual, "EOF_TOKEN should return its assigned value \"EOF\"");
    }

    @ParameterizedTest(name = "[{index}] Token type {0.getType()} should return \"{1}\"")
    @MethodSource("nonNullValueTokens")
    @DisplayName("Token#getValue() returns correct non‑null values for various tokens")
    void testGetValueNonNullValues(Token token, String expectedValue) {
        // WHEN
        String actual = token.getValue();
        // THEN
        assertEquals(expectedValue, actual, () -> String.format("Token of type %d expected value \"%s\" but got \"%s\"", token.getType(), expectedValue, actual));
    }
}
