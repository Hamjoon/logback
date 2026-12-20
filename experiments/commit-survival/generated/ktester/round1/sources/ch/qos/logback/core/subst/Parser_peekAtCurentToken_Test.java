package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Parser_peekAtCurentToken_Test {

    private Parser parser;

    private List<Token> tokenList;

    @AfterEach
    void teardownAfterEach() {
        parser = null;
        tokenList = null;
    }

    /**
     * Helper that creates a parser from a raw pattern string using the
     * {@link Tokenizer}. The tokenizer is part of the same package and
     * therefore accessible.
     */
    private Parser createParser(String pattern) throws Exception {
        Tokenizer tokenizer = new Tokenizer(pattern);
        tokenList = tokenizer.tokenize();
        return new Parser(tokenList);
    }

    private static Stream<Arguments> providePointerScenarios() {
        // Helper token factory – the real Token class has a constructor (type, value)
        Token tokenA = new Token(Token.Type.LITERAL, "abc");
        Token tokenB = new Token(Token.Type.LITERAL, "def");
        Token tokenC = new Token(Token.Type.LITERAL, "ghi");
        return Stream.of(// case 1 – list size 1, pointer 0 → first token
        Arguments.of("Pointer at start of a non‑empty list", List.of(tokenA), 0, tokenA), // case 2 – empty list, pointer 0 → null
        Arguments.of("Empty token list should yield null", List.of(), 0, null), // case 3 – list size 2, pointer == size → null
        Arguments.of("Pointer equal to list size returns null", List.of(tokenA, tokenB), 2, null), // case 4 – list size 1, pointer > size → null
        Arguments.of("Pointer greater than list size returns null", List.of(tokenA), 5, null));
    }

//     @Test
//     void peekReturnsFirstTokenWhenPointerAtStart() throws ScanException {
//         // token list will contain a single LITERAL token "abc"
//         parser = createParser("abc");
//         // pointer == 0
//         Token first = parser.peekAtCurentToken();
//         assertNotNull(first, "peekAtCurentToken should not return null for non‑empty list");
//         assertEquals(new Token(Token.Type.LITERAL, "abc"), first, "The token returned should match the expected token");
//     }

//     @Test
//     void peekReturnsNextTokenAfterAdvancingPointer() throws ScanException {
//         // two literal tokens: "a" and "b"
//         parser = createParser("a b");
//         // first peek – should be "a"
//         Token t1 = parser.peekAtCurentToken();
//         assertEquals(new Token(Token.Type.LITERAL, "a"), t1);
//         // advance the pointer (the method is package‑private, so we can call it directly)
//         parser.advanceTokenPointer();
//         // second peek – should be "b"
//         Token t2 = parser.peekAtCurentToken();
//         assertEquals(new Token(Token.Type.LITERAL, "b"), t2);
//     }

//     @Test
//     void peekReturnsNullWhenPointerBeyondEnd() throws ScanException {
//         // single token
//         parser = createParser("x");
//         // move pointer to the only token
//         // pointer == 1 (past the only element)
//         parser.advanceTokenPointer();
//         Token beyond = parser.peekAtCurentToken();
//         assertNull(beyond, "peekAtCurentToken should return null when pointer is past the last token");
//     }

    @Test
    void peekReturnsNullForEmptyTokenList() {
        // Directly construct a parser with an empty list – no need for Tokenizer
        tokenList = new ArrayList<>();
        parser = new Parser(tokenList);
        Token token = parser.peekAtCurentToken();
        assertNull(token, "peekAtCurentToken must return null for an empty token list");
    }

//     @Test
//     void multipleAdvancesEventuallyYieldNull() throws ScanException {
//         // three tokens
//         parser = createParser("p q r");
//         // advance three times – pointer will be at index 3 (size of list)
//         parser.advanceTokenPointer();
//         parser.advanceTokenPointer();
//         parser.advanceTokenPointer();
//         // now peek should be null
//         assertNull(parser.peekAtCurentToken());
//         // advancing further should keep returning null
//         parser.advanceTokenPointer();
//         assertNull(parser.peekAtCurentToken());
//     }

    /**
     * Parameterised test covering the three “normal” scenarios:
     * <ul>
     *   <li>non‑empty list, pointer inside bounds → token returned</li>
     *   <li>empty list → null</li>
     *   <li>pointer equal to size → null</li>
     *   <li>pointer greater than size → null</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("providePointerScenarios")
    void peekAtCurentToken_variousPointerPositions(String description, List<Token> tokens, int pointerPosition, Token expected) throws Exception {
        parser = new Parser(tokens);
        // set the pointer to the required position (package‑private, same package)
        parser.pointer = pointerPosition;
        Token actual = parser.peekAtCurentToken();
        assertEquals(expected, actual, description);
    }

    /**
     * Test that a middle pointer (index 1) returns the correct token.
     */
    @Test
    void peekAtCurentToken_middlePointer() {
        Token token1 = new Token(Token.Type.LITERAL, "abc");
        Token token2 = new Token(Token.Type.LITERAL, "def");
        Token token3 = new Token(Token.Type.LITERAL, "ghi");
        parser = new Parser(List.of(token1, token2, token3));
        // middle of the list
        parser.pointer = 1;
        Token result = parser.peekAtCurentToken();
        assertEquals(token2, result, "Middle pointer should return the token at index 1");
    }

    /**
     * When the internal {@code tokenList} is {@code null} the method should
     * throw a {@link NullPointerException} because it tries to call
     * {@code tokenList.size()}.
     */
    @Test
    void peekAtCurentToken_nullTokenList_throwsNPE() throws Exception {
        // Construct parser with a non‑null list first (constructor does not accept null)
        parser = new Parser(new ArrayList<>());
        // Use reflection to replace the internal list with {@code null}
        Field listField = Parser.class.getDeclaredField("tokenList");
        listField.setAccessible(true);
        listField.set(parser, null);
        assertThrows(NullPointerException.class, parser::peekAtCurentToken, "Calling peekAtCurentToken with a null tokenList should throw NullPointerException");
    }

    /**
     * When the pointer is negative, the condition {@code pointer < tokenList.size()}
     * evaluates to {@code true} and {@code tokenList.get(pointer)} is executed,
     * which must throw {@link IndexOutOfBoundsException}.
     */
    @Test
    void peekAtCurentToken_negativePointer_throwsIOOBE() {
        Token token = new Token(Token.Type.LITERAL, "xyz");
        parser = new Parser(List.of(token));
        // illegal negative index
        parser.pointer = -1;
        assertThrows(IndexOutOfBoundsException.class, parser::peekAtCurentToken, "Negative pointer should cause IndexOutOfBoundsException");
    }
}