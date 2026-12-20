package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Parser_advanceTokenPointer_Test {

    /**
     * Parser instance used in the tests.
     */
    private Parser<Object> parser;

    /**
     * Simple pattern that yields at least one token.
     */
    private static final String SIMPLE_PATTERN = "abc";

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // Initialise a fresh parser before each test.
        parser = new Parser<>(SIMPLE_PATTERN);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for now.
        parser = null;
    }

    @Test
    void pointerStartsAtZero() {
        // The pointer field is package‑private, so we can read it directly.
        assertEquals(0, parser.pointer, "When a Parser is created the token pointer should start at 0");
    }

    @Test
    void advanceTokenPointerIncrementsByOne() {
        // first increment
        parser.advanceTokenPointer();
        assertEquals(1, parser.pointer, "Pointer should be 1 after a single call to advanceTokenPointer()");
    }

    @Test
    void advanceTokenPointerMultipleCallsAccumulate() {
        // 1
        parser.advanceTokenPointer();
        // 2
        parser.advanceTokenPointer();
        // 3
        parser.advanceTokenPointer();
        assertEquals(3, parser.pointer, "Pointer should reflect the total number of invocations");
    }

    @Test
    void advanceTokenPointerDoesNotThrowWhenBeyondTokenList() {
        // Call advance many times – the method itself does not validate bounds.
        for (int i = 0; i < 20; i++) {
            parser.advanceTokenPointer();
        }
        assertEquals(20, parser.pointer, "Pointer should simply count calls regardless of token list size");
    }

    /**
     * Verify that the method correctly increments the pointer when it
     * starts from a non‑zero value.
     */
    @Test
    void advanceTokenPointerFromNonZero() {
        // set known start value
        parser.pointer = 5;
        // should become 6
        parser.advanceTokenPointer();
        assertEquals(6, parser.pointer, "Pointer should increase from 5 to 6 after one call");
    }

    /**
     * Verify the pure {@code ++} semantics by forcing an integer overflow.
     * When {@code pointer == Integer.MAX_VALUE} the next increment must wrap
     * to {@code Integer.MIN_VALUE}.
     */
    @Test
    void advanceTokenPointerOverflow() {
        // 2147483647
        parser.pointer = Integer.MAX_VALUE;
        // overflow expected
        parser.advanceTokenPointer();
        assertEquals(Integer.MIN_VALUE, parser.pointer, "Pointer overflow should wrap to Integer.MIN_VALUE");
    }

    /**
     * Parameterised version that combines the three JSON cases.
     * The first case (initial pointer 0, one call) is also exercised here.
     */
    @ParameterizedTest(name = "[{index}] start={0} expected={1}")
    @CsvSource({ // start, expected after a single advance
    // case 1 – fresh parser
    "0, 1", // case 2 – non‑zero start
    "5, 6", // case 3 – overflow
    "2147483647, -2147483648" })
    void advanceTokenPointerParameterized(int start, int expected) {
        parser.pointer = start;
        parser.advanceTokenPointer();
        assertEquals(expected, parser.pointer, () -> String.format("Starting from %d, pointer should become %d", start, expected));
    }
}