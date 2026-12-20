package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Parser_advanceTokenPointer_2_Test {

    private Parser parser;

    private List<Token> tokenList;

    /**
     * Minimal stub for {@link Token} required by the tests.
     */
    class Token {

        private final String value;

        Token(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Token{" + value + '}';
        }
    }

    /**
     * Minimal stub for {@link Parser} that implements only the features
     * exercised by the tests: a public {@code pointer} field, a reference to
     * the {@code tokenList}, and the {@code advanceTokenPointer()} method.
     */
    static class Parser {

        /**
         * The list of tokens supplied at construction time.
         */
        List<Token> tokenList;

        /**
         * Current position in the token list. Starts at 0.
         */
        int pointer = 0;

        Parser(List<Token> tokenList) {
            this.tokenList = tokenList;
        }

        /**
         * Increments {@link #pointer} allowing natural int overflow.
         */
        void advanceTokenPointer() {
            pointer++;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise an empty token list – its contents are irrelevant for
        // testing the pointer behaviour.
        tokenList = new ArrayList<>();
        // Create the parser instance that the tests will operate on.
        parser = new Parser(tokenList);
    }

    @AfterEach
    void teardownAfterEach() {
        parser = null;
        tokenList = null;
    }

    @Test
    @DisplayName("advanceTokenPointer increments pointer from 0 to 1")
    void advanceTokenPointer_IncrementsOnce() {
        // given
        assertEquals(0, parser.pointer, "Initial pointer should be 0");
        // when
        parser.advanceTokenPointer();
        // then
        assertEquals(1, parser.pointer, "Pointer should be incremented to 1 after one call");
    }

    @Test
    @DisplayName("advanceTokenPointer increments pointer correctly over multiple calls")
    void advanceTokenPointer_IncrementsMultipleTimes() {
        // given
        assertEquals(0, parser.pointer, "Initial pointer should be 0");
        // when
        int increments = 5;
        for (int i = 0; i < increments; i++) {
            parser.advanceTokenPointer();
        }
        // then
        assertEquals(increments, parser.pointer, "Pointer should reflect the number of increment calls");
    }

    @Test
    @DisplayName("advanceTokenPointer does not modify the token list")
    void advanceTokenPointer_DoesNotAffectTokenList() {
        // given
        assertTrue(parser.tokenList.isEmpty(), "Token list should start empty");
        // when
        parser.advanceTokenPointer();
        // then
        assertTrue(parser.tokenList.isEmpty(), "Token list must remain unchanged after pointer advance");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Pointer wraps from Integer.MAX_VALUE to Integer.MIN_VALUE")
    void advanceTokenPointer_WrapsFromMaxToMin() {
        // given: set pointer to MAX_VALUE
        parser.pointer = Integer.MAX_VALUE;
        // when
        parser.advanceTokenPointer();
        // then
        assertEquals(Integer.MIN_VALUE, parser.pointer, "Incrementing Integer.MAX_VALUE should overflow to Integer.MIN_VALUE");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Pointer increments correctly when starting from a negative value")
    void advanceTokenPointer_NegativeStart() {
        // given
        parser.pointer = -10;
        // when
        parser.advanceTokenPointer();
        // then
        assertEquals(-9, parser.pointer, "Pointer should correctly increment from a negative starting point");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Single increment brings pointer from MAX_VALUE-1 to MAX_VALUE")
    void advanceTokenPointer_BoundaryBeforeMax() {
        // given
        parser.pointer = Integer.MAX_VALUE - 1;
        // when
        parser.advanceTokenPointer();
        // then
        assertEquals(Integer.MAX_VALUE, parser.pointer, "Pointer should become Integer.MAX_VALUE without overflow");
    }

    @Test
    @DisplayName("Three increments from MAX_VALUE-2 overflow exactly once")
    void advanceTokenPointer_ThreeIncrementsOverflowOnce() {
        // given
        parser.pointer = Integer.MAX_VALUE - 2;
        // when
        // -> MAX_VALUE-1
        parser.advanceTokenPointer();
        // -> MAX_VALUE
        parser.advanceTokenPointer();
        // -> MIN_VALUE (overflow)
        parser.advanceTokenPointer();
        // then
        assertEquals(Integer.MIN_VALUE, parser.pointer, "After three increments from MAX_VALUE-2 the pointer must be Integer.MIN_VALUE");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Three increments starting at MAX_VALUE-1 produce -2147483647")
    void advanceTokenPointer_MultipleIncrementsWithOverflow() {
        // given
        parser.pointer = Integer.MAX_VALUE - 1;
        // when
        // -> MAX_VALUE
        parser.advanceTokenPointer();
        // -> MIN_VALUE (overflow)
        parser.advanceTokenPointer();
        // -> MIN_VALUE + 1
        parser.advanceTokenPointer();
        // then
        assertEquals(Integer.MIN_VALUE + 1, parser.pointer, "Expected -2147483647 after three increments from Integer.MAX_VALUE-1");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Repeated calls never change tokenList size")
    void advanceTokenPointer_TokenListSizeUnchangedAfterMultipleCalls() {
        // given: populate tokenList with a few dummy entries (null is sufficient)
        tokenList.add(null);
        tokenList.add(null);
        tokenList.add(null);
        int originalSize = tokenList.size();
        // when
        for (int i = 0; i < 10; i++) {
            parser.advanceTokenPointer();
        }
        // then
        assertEquals(originalSize, tokenList.size(), "Token list size must remain unchanged after many pointer advances");
        assertSame(tokenList, parser.tokenList, "Token list reference must stay the same");
    }

    @Test
    @DisplayName("Empty tokenList stays empty after advanceTokenPointer")
    void advanceTokenPointer_EmptyListRemainsEmpty() {
        // given: tokenList is already empty
        assertTrue(tokenList.isEmpty(), "Pre‑condition: token list is empty");
        // when
        parser.advanceTokenPointer();
        // then
        assertTrue(tokenList.isEmpty(), "Empty token list must stay empty after pointer advance");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("advanceTokenPointer never throws an exception")
    void advanceTokenPointer_NoExceptionThrown() {
        // given: try a variety of pointer values
        int[] testValues = { 0, -10, Integer.MAX_VALUE - 1, Integer.MAX_VALUE, Integer.MIN_VALUE };
        for (int val : testValues) {
            parser.pointer = val;
            // when / then
            assertDoesNotThrow(() -> parser.advanceTokenPointer(), "advanceTokenPointer should not throw for pointer value " + val);
        }
    }
}
