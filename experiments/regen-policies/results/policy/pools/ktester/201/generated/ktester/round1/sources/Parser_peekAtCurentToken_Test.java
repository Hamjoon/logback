package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Parser_peekAtCurentToken_Test {

    /**
     * Supplies arguments for {@link #testPeekAtCurrentToken}.
     *
     * <p>Each {@code Arguments} instance contains:
     * <ul>
     *   <li>a {@code List<String>} representing token names (or {@code null})</li>
     *   <li>the pointer value to set</li>
     *   <li>a description (used as the test name)</li>
     *   <li>the expected outcome – either a token name, {@code null},
     *       or an exception class</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> peekAtCurrentTokenProvider() {
        return Stream.of(// 1. Pointer at start of non‑empty list → first token
        Arguments.of(Arrays.asList("token1", "token2", "token3"), 0, "When pointer is at the start of a non‑empty token list, the method should return the first token.", "token1"), // 2. Pointer at last element → that token
        Arguments.of(Arrays.asList("tokenA", "tokenB"), 1, "When pointer points to the last element, the method returns that token.", "tokenB"), // 3. Pointer equals size → null
        Arguments.of(Arrays.asList("t1", "t2"), 2, "When pointer equals the size of the list, the method returns null (no more tokens).", null), // 4. Empty list → null (pointer 0)
        Arguments.of(Collections.emptyList(), 0, "Empty token list should always result in null regardless of pointer value within bounds.", null), // 5. Single‑element list, pointer beyond → null
        Arguments.of(Arrays.asList("only"), 1, "Pointer beyond the single element list returns null.", null), // 6. Negative pointer → IndexOutOfBoundsException
        Arguments.of(Arrays.asList("x", "y"), -1, "Negative pointer leads to IndexOutOfBoundsException from List#get.", IndexOutOfBoundsException.class), // 7. Null token list → NullPointerException
        Arguments.of(null, 0, "When tokenList is null, peekAtCurentToken() should throw NullPointerException because it tries to call size() on a null reference.", NullPointerException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void peekReturnsFirstTokenWhenListIsNonEmpty() {
        // given – a parser built from a non‑empty token list
        Token token0 = Mockito.mock(Token.class);
        Token token1 = Mockito.mock(Token.class);
        List<Token> tokens = Arrays.asList(token0, token1);
        Parser parser = new Parser(tokens);
        // when – we peek at the current token
        Token peeked = parser.peekAtCurentToken();
        // then – the returned token is the very first element of the list
        assertNotNull(peeked, "peekAtCurentToken should not return null for a non‑empty list");
        assertSame(tokens.get(0), peeked, "peeked token must be the first token in the list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void peekReflectsPointerMovement() {
        // given – a parser whose token list contains several tokens
        Token t0 = Mockito.mock(Token.class);
        Token t1 = Mockito.mock(Token.class);
        Token t2 = Mockito.mock(Token.class);
        Token t3 = Mockito.mock(Token.class);
        List<Token> tokens = Arrays.asList(t0, t1, t2, t3);
        Parser parser = new Parser(tokens);
        // when – we peek without moving the pointer
        Token firstPeek = parser.peekAtCurentToken();
        // then – it is the first token
        assertSame(t0, firstPeek);
        // advance three times to land on the last token
        // now points to token 1
        parser.advanceTokenPointer();
        // now points to token 2
        parser.advanceTokenPointer();
        // now points to token 3 (the last one)
        parser.advanceTokenPointer();
        // when – we peek again
        Token lastPeek = parser.peekAtCurentToken();
        // then – we obtain the last token
        assertSame(t3, lastPeek);
        // advance once more – pointer is now beyond the list size
        parser.advanceTokenPointer();
        // when – we peek after the end of the list
        Token beyondPeek = parser.peekAtCurentToken();
        // then – null is returned
        assertNull(beyondPeek, "peekAtCurentToken should return null when pointer is past the end");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void peekReturnsNullForEmptyTokenList() {
        // given – a parser constructed with an empty list
        Parser parser = new Parser(new ArrayList<>());
        // when – we peek at the current token
        Token peeked = parser.peekAtCurentToken();
        // then – the result must be null
        assertNull(peeked, "peekAtCurentToken should return null for an empty token list");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("peekAtCurrentTokenProvider")
    void testPeekAtCurrentToken(List<String> tokenNames, Integer pointer, String description, Object expected) throws Exception {
        // -----------------------------------------------------------------
        // Build the token list (or null) according to the test data.
        // -----------------------------------------------------------------
        List<Token> tokenList = null;
        Map<String, Token> nameToMock = new HashMap<>();
        if (tokenNames != null) {
            tokenList = new ArrayList<>();
            for (String name : tokenNames) {
                Token mockToken = Mockito.mock(Token.class);
                // No need to stub toString(); the test only checks identity.
                tokenList.add(mockToken);
                nameToMock.put(name, mockToken);
            }
        }
        // -----------------------------------------------------------------
        // Create the parser instance.
        // -----------------------------------------------------------------
        Parser parser = new Parser(tokenList);
        // -----------------------------------------------------------------
        // Force the internal pointer to the required value using reflection.
        // -----------------------------------------------------------------
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, pointer);
        // -----------------------------------------------------------------
        // Execute the method under test and verify the outcome.
        // -----------------------------------------------------------------
        if (expected instanceof Class) {
            // Expected an exception.
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, parser::peekAtCurentToken, "Expected " + exClass.getSimpleName() + " for case: " + description);
        } else if (expected == null) {
            // Expected null result.
            Token result = parser.peekAtCurentToken();
            assertNull(result, "peekAtCurentToken should return null for case: " + description);
        } else {
            // Expected a specific token (identified by its name).
            String expectedName = (String) expected;
            Token expectedToken = nameToMock.get(expectedName);
            Token result = parser.peekAtCurentToken();
            assertNotNull(result, "Result should not be null for case: " + description);
            assertSame(expectedToken, result, "Returned token does not match expected token for case: " + description);
        }
    }
}
