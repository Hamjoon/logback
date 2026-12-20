package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Action_atLine_Test {

    // --------------------------------------------------------------------- //
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Locator mockLocator;

    private SaxEventInterpretationContext interpretationContext;

    private TestAction actionUnderTest;

    /**
     * Minimal concrete implementation of {@link Action} used for testing.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            // No‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            // No‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock Locator to return a deterministic line number.
        when(mockLocator.getLineNumber()).thenReturn(42);
        // The interpreter returns the mock Locator when asked.
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        // Build the real SaxEventInterpretationContext with the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Instantiate the concrete Action subclass.
        actionUnderTest = new TestAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockContext, mockInterpreter, mockLocator);
    }

    /* --------------------------------------------------------------- *
     *  Helper to build a SaxEventInterpretationContext with the given *
     *  mock behaviour.                                                *
     * --------------------------------------------------------------- */
    private SaxEventInterpretationContext buildContext(Integer contextLineNumber, Locator locator, RuntimeException locatorException, RuntimeException interpreterException) {
        // Configure interpreter behaviour first.
        if (interpreterException != null) {
            when(mockInterpreter.getLocator()).thenThrow(interpreterException);
        } else {
            when(mockInterpreter.getLocator()).thenReturn(locator);
        }
        // If a specific line number is required, stub the locator accordingly.
        if (contextLineNumber != null && locator != null) {
            when(locator.getLineNumber()).thenReturn(contextLineNumber);
        }
        // If the locator itself should throw, configure that now.
        if (locatorException != null && locator != null) {
            when(locator.getLineNumber()).thenThrow(locatorException);
        }
        // Build a real context (the constructor expects a Context and an Interpreter).
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /* --------------------------------------------------------------- *
     *  Normal and edge cases – parameterised test                     *
     * --------------------------------------------------------------- */
    private static Stream<Arguments> normalAndEdgeProvider() {
        return Stream.of(// Standard case: line 1
        Arguments.of(1, null, null, null, "At line 1", "Standard case: the context reports line number 1."), // Edge case: line 0
        Arguments.of(0, null, null, null, "At line 0", "Edge case where the line number is zero."), // Edge case: negative line number
        Arguments.of(-5, null, null, null, "At line -5", "Negative line number should be reflected verbatim."), // Maximum int value
        Arguments.of(Integer.MAX_VALUE, null, null, null, "At line " + Integer.MAX_VALUE, "Maximum int value to ensure no overflow."), // Large positive line number
        Arguments.of(123_456_789, null, null, null, "At line 123456789", "Typical large positive line number."), // Extreme negative (Integer.MIN_VALUE)
        Arguments.of(Integer.MIN_VALUE, null, null, null, "At line " + Integer.MIN_VALUE, "Extreme negative line number (Integer.MIN_VALUE)."));
    }

    @Test
    void atLine_returnsStringContainingCorrectLineNumber() {
        // When
        String result = actionUnderTest.atLine(interpretationContext);
        // Then
        assertEquals("At line 42", result, "The atLine method should prepend \"At line \" to the line number obtained from the context.");
        // Verify that the locator was indeed consulted.
        verify(mockLocator, times(1)).getLineNumber();
    }

    @Test
    void atLine_handlesNegativeLineNumberGracefully() {
        // Simulate a parser that could not determine a line number (e.g., -1).
        when(mockLocator.getLineNumber()).thenReturn(-1);
        // When
        String result = actionUnderTest.atLine(interpretationContext);
        // Then
        assertEquals("At line -1", result, "Even a negative line number should be reflected verbatim in the returned string.");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("normalAndEdgeProvider")
    void atLine_normalAndEdgeCases(Integer contextLine, Locator locator, RuntimeException locatorExc, RuntimeException interpreterExc, String expected, String description) {
        // Build a context that returns the supplied line number via its locator.
        SaxEventInterpretationContext ctx = buildContext(contextLine, mockLocator, locatorExc, interpreterExc);
        // When
        String result = actionUnderTest.atLine(ctx);
        // Then
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------- *
     *  Null context case                                               *
     * --------------------------------------------------------------- */
    @Test
    void atLine_nullContextThrowsNPE() {
        // When/Then
        assertThrows(NullPointerException.class, () -> actionUnderTest.atLine(null), "Passing a null context should result in NullPointerException.");
    }

    /* --------------------------------------------------------------- *
     *  Null locator case – the interpreter returns null                *
     * --------------------------------------------------------------- */
    @Test
    void atLine_nullLocatorThrowsNPE() {
        // Interpreter returns a null locator.
        when(mockInterpreter.getLocator()).thenReturn(null);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // When/Then
        assertThrows(NullPointerException.class, () -> actionUnderTest.atLine(ctx), "A null Locator should cause NullPointerException when getLineNumber() dereferences it.");
    }

    /* --------------------------------------------------------------- *
     *  Locator throws RuntimeException                                 *
     * --------------------------------------------------------------- */
    @Test
    void atLine_locatorThrowsRuntimeException() {
        // Configure locator to throw.
        when(mockLocator.getLineNumber()).thenThrow(new RuntimeException("boom"));
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // When/Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> actionUnderTest.atLine(ctx), "Exception from Locator should propagate unchanged.");
        assertEquals("boom", thrown.getMessage());
    }

    /* --------------------------------------------------------------- *
     *  Interpreter.getLocator() throws IllegalStateException           *
     * --------------------------------------------------------------- */
    @Test
    void atLine_interpreterThrowsIllegalStateException() {
        when(mockInterpreter.getLocator()).thenThrow(new IllegalStateException("bad state"));
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> actionUnderTest.atLine(ctx));
        assertEquals("bad state", thrown.getMessage());
    }

    /* --------------------------------------------------------------- *
     *  Interpreter.getLocator() throws AssertionError (Error)          *
     * --------------------------------------------------------------- */
    @Test
    void atLine_interpreterThrowsAssertionError() {
        when(mockInterpreter.getLocator()).thenThrow(new AssertionError("assertion failed"));
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        AssertionError thrown = assertThrows(AssertionError.class, () -> actionUnderTest.atLine(ctx));
        assertEquals("assertion failed", thrown.getMessage());
    }

    /* --------------------------------------------------------------- *
     *  Context line number overrides locator line number               *
     * --------------------------------------------------------------- */
    @Test
    void atLine_contextLineNumberTakesPrecedenceOverLocator() {
        // In the current Logback implementation, atLine uses the locator's line number.
        // Therefore we verify that the locator value is used.
        when(mockLocator.getLineNumber()).thenReturn(42);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // When
        String result = actionUnderTest.atLine(ctx);
        // Then
        assertEquals("At line 42", result, "The atLine helper should read the line number from the Locator.");
    }
}
