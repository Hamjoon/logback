package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Parser_expectNotNull_Test {

    // parser instance used for all tests
    private Parser<Object> parser;

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // Initialise a parser with a harmless pattern so that the internal
        // token list is populated.  The pattern "a" yields a single literal
        // token and does not throw a ScanException.
        parser = new Parser<>("a");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        parser = null;
    }

    /**
     * Supplies the three edge‑case inputs described in the JSON test data:
     * <ul>
     *   <li>non‑empty description</li>
     *   <li>empty description</li>
     *   <li>null description</li>
     * </ul>
     */
    private static Stream<Arguments> nullTokenCases() {
        return Stream.of(// case 1 – normal non‑empty expected string
        arguments((Token) null, "someKeyword", "All tokens consumed but was expecting someKeyword"), // case 2 – empty expected string (should end with a space)
        arguments((Token) null, "", "All tokens consumed but was expecting "), // case 3 – expected string itself is null (String.valueOf(null) yields "null")
        arguments((Token) null, null, "All tokens consumed but was expecting null"));
    }

    @Test
    void expectNotNullShouldThrowWhenTokenIsNull() {
        // GIVEN
        Token nullToken = null;
        String expectedDescription = "a LITERAL or '%'";
        // WHEN / THEN
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> parser.expectNotNull(nullToken, expectedDescription));
        // Verify the exception message follows the contract of the method.
        String expectedMessage = "All tokens consumed but was expecting " + expectedDescription;
        assertEquals(expectedMessage, ise.getMessage());
    }

    @Test
    void expectNotNullShouldNotThrowWhenTokenIsPresent() {
        // GIVEN
        // Create a dummy token – the concrete type/value is irrelevant for the
        // behaviour of expectNotNull; we only need a non‑null instance.
        Token dummyToken = new Token(0, "dummy");
        String expectedDescription = "any token";
        // WHEN / THEN
        assertDoesNotThrow(() -> parser.expectNotNull(dummyToken, expectedDescription));
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the three JSON‑specified null‑token cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "expectNotNull throws when token=null, expected=\"{1}\"")
    @MethodSource("nullTokenCases")
    void expectNotNullThrowsWhenTokenIsNull(Token token, String expectedDescription, String expectedMessage) {
        // WHEN / THEN
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> parser.expectNotNull(token, expectedDescription));
        // Verify the exact message – the method concatenates the supplied
        // description verbatim, even when it is an empty string or null.
        assertEquals(expectedMessage, ise.getMessage());
    }
}
