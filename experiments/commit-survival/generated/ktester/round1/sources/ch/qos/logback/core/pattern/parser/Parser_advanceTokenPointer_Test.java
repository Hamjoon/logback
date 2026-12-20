package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Parser_advanceTokenPointer_Test {

    /**
     * The parser instance used in the tests.
     */
    private Parser<Object> parser;

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // Construct a parser with a non‑empty pattern – the actual pattern content
        // does not influence the pointer‑increment logic.
        parser = new Parser<>("simplePattern");
        // Verify the constructor leaves the pointer at its documented start value.
        assertEquals(0, parser.pointer, "Pointer should start at 0 after construction");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        parser = null;
    }

    /**
     * Provides a stream of arguments: initial pointer value, number of calls,
     * expected final value.
     */
    private static Stream<Arguments> overflowScenarios() {
        return Stream.of(// start at MAX_VALUE, 1 call -> MIN_VALUE
        Arguments.of(Integer.MAX_VALUE, 1, Integer.MIN_VALUE), // start at MAX_VALUE-1, 2 calls -> MIN_VALUE
        Arguments.of(Integer.MAX_VALUE - 1, 2, Integer.MIN_VALUE), // start at MIN_VALUE, 1 call -> MIN_VALUE+1
        Arguments.of(Integer.MIN_VALUE, 1, Integer.MIN_VALUE + 1), // start at -1, 1 call -> 0
        Arguments.of(-1, 1, 0), // start at MAX_VALUE, 5 calls -> MIN_VALUE+4
        Arguments.of(Integer.MAX_VALUE, 5, Integer.MIN_VALUE + 4));
    }

    @Test
    void advanceTokenPointer_onceIncrementsPointer() {
        // Act
        parser.advanceTokenPointer();
        // Assert
        assertEquals(1, parser.pointer, "Pointer should be incremented to 1 after a single call");
    }

    @Test
    void advanceTokenPointer_multipleCallsAccumulate() {
        // Act
        // 1
        parser.advanceTokenPointer();
        // 2
        parser.advanceTokenPointer();
        // 3
        parser.advanceTokenPointer();
        // Assert
        assertEquals(3, parser.pointer, "Pointer should reflect the total number of invocations");
    }

    @Test
    void advanceTokenPointer_afterParseReflectsConsumedTokens() throws ScanException {
        // Arrange: the pattern "abc%xyz" yields three tokens (LITERAL, '%', SIMPLE_KEYWORD)
        Parser<Object> p = new Parser<>("abc%xyz");
        // Act: parsing consumes the whole token list
        p.parse();
        // The parser should have moved its pointer to the end of the token list.
        // We cannot directly access the token list size, but we know that after a
        // successful parse the pointer must be greater than zero.
        assertTrue(p.pointer > 0, "Pointer should be > 0 after parsing");
        int pointerAfterParse = p.pointer;
        // Call advanceTokenPointer once more and verify it increments further.
        p.advanceTokenPointer();
        assertEquals(pointerAfterParse + 1, p.pointer, "Pointer should increase by one after calling advanceTokenPointer post‑parse");
    }

    @Test
    void advanceTokenPointer_pointerInitiallyMinusOne() {
        // Arrange: set pointer to -1 (a legal but unusual start value)
        parser.pointer = -1;
        // Act
        parser.advanceTokenPointer();
        // Assert
        assertEquals(0, parser.pointer, "Pointer should increment from -1 to 0");
    }

    @Test
    void advanceTokenPointer_pointerAtIntegerMaxValueWrapsToMinValue() {
        // Arrange
        parser.pointer = Integer.MAX_VALUE;
        // Act
        parser.advanceTokenPointer();
        // Assert
        assertEquals(Integer.MIN_VALUE, parser.pointer, "Incrementing Integer.MAX_VALUE should wrap to Integer.MIN_VALUE");
    }

    @Test
    void advanceTokenPointer_twoStepsFromMaxMinusOne() {
        // Arrange: start one step before overflow
        parser.pointer = Integer.MAX_VALUE - 1;
        // Act
        // reaches Integer.MAX_VALUE
        parser.advanceTokenPointer();
        // wraps to Integer.MIN_VALUE
        parser.advanceTokenPointer();
        // Assert
        assertEquals(Integer.MIN_VALUE, parser.pointer, "Two increments from Integer.MAX_VALUE-1 should end at Integer.MIN_VALUE");
    }

    @Test
    void advanceTokenPointer_fromIntegerMinValueIncrements() {
        // Arrange
        parser.pointer = Integer.MIN_VALUE;
        // Act
        parser.advanceTokenPointer();
        // Assert
        assertEquals(Integer.MIN_VALUE + 1, parser.pointer, "Incrementing Integer.MIN_VALUE should yield Integer.MIN_VALUE + 1");
    }

    @Test
    void advanceTokenPointer_fiveCallsFromMaxValue() {
        // Arrange
        parser.pointer = Integer.MAX_VALUE;
        // Act: five successive increments
        for (int i = 0; i < 5; i++) {
            parser.advanceTokenPointer();
        }
        // Expected: first call wraps to MIN_VALUE, then +4
        int expected = Integer.MIN_VALUE + 4;
        assertEquals(expected, parser.pointer, "Five increments from Integer.MAX_VALUE should end at Integer.MIN_VALUE + 4");
    }

    @Test
    void advanceTokenPointer_withEmptyPattern() throws ScanException {
        // Arrange: a parser built from an empty pattern yields an empty token list
        Parser<Object> emptyParser = new Parser<>("");
        // Act
        emptyParser.advanceTokenPointer();
        // Assert
        assertEquals(1, emptyParser.pointer, "Pointer should increment to 1 even when token list is empty");
    }

    @ParameterizedTest(name = "pointer={0}, calls={1} => expected={2}")
    @MethodSource("overflowScenarios")
    void advanceTokenPointer_parameterizedOverflow(int start, int calls, int expected) {
        // Arrange
        parser.pointer = start;
        // Act
        for (int i = 0; i < calls; i++) {
            parser.advanceTokenPointer();
        }
        // Assert
        assertEquals(expected, parser.pointer, () -> String.format("After %d call(s) from %d, pointer should be %d", calls, start, expected));
    }
}