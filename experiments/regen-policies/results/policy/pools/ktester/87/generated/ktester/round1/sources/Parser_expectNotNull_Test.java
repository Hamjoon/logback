package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import ch.qos.logback.core.spi.ScanException;

class Parser_expectNotNull_Test {

    /**
     * A parser instance used for the tests. The concrete pattern does not matter because we
     *  never invoke any parsing logic – we only need a constructed object.
     */
    private Parser<Object> parser;

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // The concrete pattern does not matter – we only need a parsable instance.
        parser = new Parser<>("dummy");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple test.
        parser = null;
    }

    /**
     * Helper to create a non‑null {@link Token}. The exact values are irrelevant
     * for {@code expectNotNull}; only the reference being non‑null matters.
     */
    private static Token anyToken() {
        return new Token(0, "any", Collections.emptyList());
    }

    /**
     * Provides all test data for {@link #expectNotNull_throwsWhenTokenIsNull}.
     */
    private static Stream<Arguments> nullTokenExceptionProvider() {
        return Stream.of(// simple identifier
        arguments(null, "identifier"), // empty string
        arguments(null, ""), // null description (String literal null)
        arguments(null, (String) null), // complex description with spaces and special characters
        arguments(null, "complex description: xyz-123_!@#"), // whitespace only
        arguments(null, "   "), // newline character
        arguments(null, "\nnew line"), // Unicode emoji
        arguments(null, "emoji 🚀"), // very long string (2 KB of 'a')
        arguments(null, "a".repeat(2048)));
    }

    /**
     * Provides all test data for {@link #expectNotNull_doesNotThrowWhenTokenIsNotNull}.
     */
    private static Stream<Arguments> nonNullTokenNoExceptionProvider() {
        Token sample = new Token(0, "sample", Collections.emptyList());
        return Stream.of(arguments(sample, "any"), arguments(sample, null), arguments(sample, ""), arguments(sample, "   "), // tabs, carriage returns, newline
        arguments(sample, "\t\r\n"), arguments(sample, "special chars: \t \r \n"), arguments(sample, "emoji 🚀"));
    }

    /**
     * Verify that {@code expectNotNull} throws an {@link IllegalStateException}
     * when the supplied token is {@code null}.
     */
//     @Test
//     void expectNotNull_throwsWhenTokenIsNull() {
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> parser.expectNotNull(token, expectedDescription));
//         // Build the expected message fragment.
//         String expectedFragment = "All tokens consumed but was expecting " + String.valueOf(expectedDescription);
//         assertTrue(ise.getMessage().contains(expectedFragment), () -> "Exception message [" + ise.getMessage() + "] should contain [" + expectedFragment + "]");
//     }

    /**
     * Verify that {@code expectNotNull} does **not** throw when a non‑null token is supplied.
     */
//     @Test
//     void expectNotNull_doesNotThrowWhenTokenIsNotNull() {
//         assertDoesNotThrow(() -> parser.expectNotNull(token, description));
//     }

    /**
     * Verify that a non‑null token with a normal description does not throw.
     * This test mirrors the original example in the framework.
     */
    @Test
    void expectNotNull_doesNotThrowWhenTokenIsNotNull_legacy() {
        Token token = new Token(0, "any", Collections.emptyList());
        assertDoesNotThrow(() -> parser.expectNotNull(token, "any description"));
    }

    /**
     * Verify that a {@code null} token with an empty description still
     * produces the correct exception message (the description part is empty).
     */
    @Test
    void expectNotNull_throwsWhenTokenIsNull_EmptyDescription() {
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> parser.expectNotNull(null, ""));
        assertEquals("All tokens consumed but was expecting ", ise.getMessage());
    }
}