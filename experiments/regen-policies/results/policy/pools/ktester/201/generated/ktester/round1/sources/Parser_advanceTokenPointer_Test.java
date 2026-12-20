package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class Parser_advanceTokenPointer_Test {

    /**
     * Supplies arguments for {@link #pointerIncrementBehavior(int, int, int, String)}.
     *
     * <ul>
     *   <li>Default pointer (0) incremented once → 1</li>
     *   <li>Manually set to 5, increment once → 6</li>
     *   <li>Three consecutive increments from 0 → 3</li>
     *   <li>Overflow: start at {@link Integer#MAX_VALUE}, increment once → {@link Integer#MIN_VALUE}</li>
     * </ul>
     */
    private static Stream<Arguments> pointerIncrementProvider() {
        return Stream.of(Arguments.of(0, 1, 1, "When the parser is instantiated with pointer 0, calling advanceTokenPointer() increments it to 1."), Arguments.of(5, 1, 6, "Manually set the parser's pointer to 5, then invoke advanceTokenPointer(); pointer should become 6."), Arguments.of(0, 3, 3, "Invoke advanceTokenPointer() three consecutive times starting from 0; pointer should be 3."), Arguments.of(Integer.MAX_VALUE, 1, Integer.MIN_VALUE, "Set pointer to Integer.MAX_VALUE and call advanceTokenPointer(); overflow leads to Integer.MIN_VALUE."));
    }

    /**
     * Supplies arguments for {@link #negativeStartPointerBehavior(int, int, String)}.
     *
     * <ul>
     *   <li>Start at -1 → 0</li>
     *   <li>Start at -100 → -99</li>
     * </ul>
     */
    private static Stream<Arguments> negativePointerProvider() {
        return Stream.of(Arguments.of(-1, 0, "Set pointer to -1 and invoke advanceTokenPointer(); it should become 0."), Arguments.of(-100, -99, "Set pointer to -100 and invoke advanceTokenPointer(); it should become -99."));
    }

    /**
     * Verify that {@code advanceTokenPointer()} moves the internal pointer forward
     * and consequently changes the token returned by {@code getCurentToken()}.
     */
    @Test
    void pointerIsAdvancedByOne() throws Exception {
        // pattern that yields at least two tokens: a literal followed by a percent sign
        Parser<Object> parser = new Parser<>("abc%def");
        // token at the initial position (pointer == 0)
        Token first = parser.getCurentToken();
        assertNotNull(first, "First token should not be null");
        // remember its value for later comparison
        Object firstValue = first.getValue();
        // advance the pointer once
        parser.advanceTokenPointer();
        // token at the new position (pointer == 1)
        Token second = parser.getCurentToken();
        assertNotNull(second, "Second token should not be null");
        Object secondValue = second.getValue();
        // the two tokens must be different – the pointer really moved
        assertNotEquals(firstValue, secondValue, "After advancing the pointer the current token must be different");
    }

    /**
     * Verify that multiple calls to {@code advanceTokenPointer()} keep moving the pointer
     * forward until the token list is exhausted, after which {@code getCurentToken()}
     * returns {@code null}.
     */
    @Test
    void pointerCanBeAdvancedBeyondLastToken() throws Exception {
        // a simple pattern with three tokens: LITERAL, '%', LITERAL
        Parser<Object> parser = new Parser<>("a%b");
        // advance through all existing tokens
        // now at token 1
        parser.advanceTokenPointer();
        // now at token 2
        parser.advanceTokenPointer();
        // now beyond the last token
        parser.advanceTokenPointer();
        // after moving past the last token the current token should be null
        Token afterEnd = parser.getCurentToken();
        assertNull(afterEnd, "When the pointer is past the last token, getCurentToken() must return null");
    }

    /**
     * Test various pointer increment scenarios, including normal increments,
     * multiple consecutive calls and integer overflow.
     *
     * @param start   initial value of the private {@code pointer} field
     * @param calls   how many times {@code advanceTokenPointer()} should be invoked
     * @param expected expected value of {@code pointer} after the calls
     * @param description textual description used as the test name
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("pointerIncrementProvider")
    void pointerIncrementBehavior(int start, int calls, int expected, String description) throws Exception {
        // pattern is irrelevant for pointer tests
        Parser<Object> parser = new Parser<>("dummy");
        // Set the private field 'pointer' via reflection
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, start);
        // Invoke the method the required number of times
        for (int i = 0; i < calls; i++) {
            parser.advanceTokenPointer();
        }
        int actual = pointerField.getInt(parser);
        assertEquals(expected, actual, () -> String.format("After %d call(s) starting from %d, pointer should be %d but was %d", calls, start, expected, actual));
    }

    /**
     * Test pointer behaviour when it starts with negative values.
     *
     * @param start   initial (negative) value of the private {@code pointer}
     * @param expected expected value after a single increment
     * @param description description used as the test name
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("negativePointerProvider")
    void negativeStartPointerBehavior(int start, int expected, String description) throws Exception {
        Parser<Object> parser = new Parser<>("dummy");
        // Set initial negative pointer via reflection
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, start);
        // Single increment
        parser.advanceTokenPointer();
        int actual = pointerField.getInt(parser);
        assertEquals(expected, actual, () -> String.format("Starting from %d, after one increment pointer should be %d but was %d", start, expected, actual));
    }
}
