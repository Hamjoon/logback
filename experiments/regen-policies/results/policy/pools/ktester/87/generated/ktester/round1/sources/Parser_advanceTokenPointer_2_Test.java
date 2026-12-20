package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Parser#advanceTokenPointer()}.
 *
 * The method simply increments the internal {@code pointer} field.
 * These tests verify that the increment behavior works as expected
 * under various scenarios.
 */
class Parser_advanceTokenPointer_2_Test{

    private Parser parser;
    private List<Token> tokenList;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a simple token list – the actual content is irrelevant
        // because {@code advanceTokenPointer()} does not inspect the list.
        tokenList = new ArrayList<>();
        tokenList.add(new Token(Token.Type.LITERAL, "a"));
        tokenList.add(new Token(Token.Type.LITERAL, "b"));
        tokenList.add(new Token(Token.Type.LITERAL, "c"));

        parser = new Parser(tokenList);
        // Ensure the pointer starts at the expected default value (0).
        assertEquals(0, parser.pointer, "Pointer should start at 0 before each test");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        parser = null;
        tokenList = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void advanceTokenPointer_once_incrementsPointerByOne() {
        // Given: pointer is 0 (verified in @BeforeEach)
        // When:
        parser.advanceTokenPointer();
        // Then:
        assertEquals(1, parser.pointer, "Pointer should be incremented to 1 after a single call");
    }

    @Test
    void advanceTokenPointer_multipleCalls_accumulatesCorrectly() {
        // Given: pointer is 0
        // When:
        parser.advanceTokenPointer(); // -> 1
        parser.advanceTokenPointer(); // -> 2
        parser.advanceTokenPointer(); // -> 3
        // Then:
        assertEquals(3, parser.pointer, "Pointer should reflect three increments");
    }

    @Test
    void advanceTokenPointer_beyondTokenListSize_isAllowed() {
        // Given: token list size is 3, pointer starts at 0
        // When: advance more times than there are tokens
        for (int i = 0; i < 5; i++) {
            parser.advanceTokenPointer();
        }
        // Then: pointer simply reflects the number of calls; no exception is thrown.
        assertEquals(5, parser.pointer, "Pointer should be 5 after five increments, even though list size is 3");
    }

    @Test
    void advanceTokenPointer_doesNotModifyTokenList() {
        // Given: original token list content
        List<Token> original = new ArrayList<>(tokenList);
        // When:
        parser.advanceTokenPointer();
        parser.advanceTokenPointer();
        // Then: token list remains unchanged
        assertEquals(original, parser.tokenList, "Token list should remain unchanged after advancing pointer");
    }
}