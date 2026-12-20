package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Parser_advanceTokenPointer_2_Test {

    /**
     * Parser instance under test.
     */
    private Parser parser;

    /**
     * Token list used to construct the parser – the actual content is irrelevant
     * for the pointer‑advancing logic.
     */
    private List<Token> tokenList;

    @BeforeEach
    void setupBeforeEach()throws Exception {
        // Use the real Tokenizer to obtain a non‑empty token list.
        Tokenizer tokenizer = new Tokenizer("abc");
        tokenList = tokenizer.tokenize();
        parser = new Parser(tokenList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        parser = null;
        tokenList = null;
    }

    private static Stream<Arguments> provideEdgeCaseData() {
        return Stream.of(// overflow from MAX_VALUE to MIN_VALUE
        Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE), // negative start value should simply increment to 0
        Arguments.of(-1, 0), // MIN_VALUE incremented by one
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE + 1));
    }

    @Test
    void advanceTokenPointer_incrementsPointerByOne() {
        // Initial state – pointer starts at 0 (as defined in Parser).
        assertEquals(0, parser.pointer, "Initial pointer value should be 0");
        // Invoke the method under test.
        parser.advanceTokenPointer();
        // Verify that the pointer moved exactly one step forward.
        assertEquals(1, parser.pointer, "Pointer should be incremented to 1 after one call");
    }

    @Test
    void advanceTokenPointer_multipleCallsAccumulate() {
        // Call the method three times.
        parser.advanceTokenPointer();
        parser.advanceTokenPointer();
        parser.advanceTokenPointer();
        // Expected pointer value is 3.
        assertEquals(3, parser.pointer, "Pointer should reflect the total number of invocations (3)");
    }

    @Test
    void advanceTokenPointer_doesNotAlterTokenList() {
        // Capture the original size of the token list.
        int originalSize = tokenList.size();
        // Advance the pointer a few times.
        parser.advanceTokenPointer();
        parser.advanceTokenPointer();
        // The token list should remain unchanged.
        assertEquals(originalSize, tokenList.size(), "Token list size must stay constant after advancing the pointer");
    }

    @Test
    void advanceTokenPointer_manualStartValue() {
        // Manually set pointer to 5, then advance.
        parser.pointer = 5;
        parser.advanceTokenPointer();
        assertEquals(6, parser.pointer, "When starting from 5 the pointer must become 6 after one call");
    }

    @ParameterizedTest(name = "{index} => initial={0}, expected={1}")
    @MethodSource("provideEdgeCaseData")
    void advanceTokenPointer_edgeCases(int initialPointer, int expectedPointer) {
        // Directly set the (package‑private) pointer field.
        parser.pointer = initialPointer;
        parser.advanceTokenPointer();
        assertEquals(expectedPointer, parser.pointer, () -> String.format("Starting from %d, pointer should become %d", initialPointer, expectedPointer));
    }

    @Test
    void advanceTokenPointer_thousandRepeatedCalls() {
        final int repeat = 1000;
        for (int i = 0; i < repeat; i++) {
            parser.advanceTokenPointer();
        }
        assertEquals(repeat, parser.pointer, "After 1,000 calls the pointer must equal 1,000");
    }

    @Test
    void advanceTokenPointer_pointerBeyondTokenListBounds() {
        // Position the pointer exactly at tokenList.size()
        parser.pointer = tokenList.size();
        // Advance once – no exception should be thrown.
        parser.advanceTokenPointer();
        assertEquals(tokenList.size() + 1, parser.pointer, "Pointer should be size+1 when starting at size");
    }
}