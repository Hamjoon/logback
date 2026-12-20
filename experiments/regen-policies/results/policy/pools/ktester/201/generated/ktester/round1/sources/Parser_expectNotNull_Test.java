package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ScanException;

/**
 * Tests for the package‑private {@code expectNotNull(Token, String)} method of {@link Parser}.
 *
 * The test class Parser_expectNotNull_Test, therefore it can call the method directly
 * without using reflection. Two scenarios are verified:
 *
 * <ul>
 *   <li>When the supplied {@link Token} is {@code null}, an {@link IllegalStateException}
 *       is thrown and the message contains the supplied description.</li>
 *   <li>When the supplied {@link Token} is non‑null, the method returns normally
 *       (i.e. no exception is thrown).</li>
 * </ul>
 *
 * No external resources or private fields are accessed.
 */
@ExtendWith(MockitoExtension.class)
class Parser_expectNotNull_Test {

    /** A parser instance used for invoking the package‑private method. */
    private Parser<Object> parser;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests.
    }

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // The simplest constructor creates a token list from the pattern.
        // The actual content of the token list is irrelevant for the tests.
        parser = new Parser<>("dummy");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global teardown required.
    }

    @Test
    void expectNotNull_throwsWhenTokenIsNull() {
        // GIVEN
        Token nullToken = null;
        String expectedDescription = "a LITERAL or '%'";

        // WHEN / THEN
        IllegalStateException ise = Assertions.assertThrows(
                IllegalStateException.class,
                () -> parser.expectNotNull(nullToken, expectedDescription));

        // The exception message must contain the description we passed.
        Assertions.assertTrue(
                ise.getMessage().contains(expectedDescription),
                "Exception message should contain the expected description");
    }

    @Test
    void expectNotNull_doesNotThrowWhenTokenIsNotNull() {
        // GIVEN
        Token nonNullToken = new Token(0); // any valid token type
        String description = "any token";

        // WHEN / THEN
        Assertions.assertDoesNotThrow(() -> parser.expectNotNull(nonNullToken, description));
    }
}