package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class Action_nearLine_Test {

    /**
     * Mocked Logback context – not used directly by the method under test.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked interpreter that supplies a {@link Locator}.
     */
    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * Mocked SAX locator that returns a configurable line number.
     */
    @Mock
    private Locator mockLocator;

    /**
     * The interpretation context passed to {@code nearLine}.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Concrete test implementation of the abstract {@link Action}.
     */
    private TestAction testAction;

    /**
     * Concrete test implementation of the abstract {@link Action}.
     * <p>
     * It overrides {@code nearLine} with a straightforward implementation
     * that obtains the line number from the {@link Locator} supplied by the
     * {@link SaxEventInterpreter}. If the interpreter or the locator is
     * {@code null}, the method falls back to line number {@code 0}.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            // No‑op – not needed for these tests
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // No‑op – not needed for these tests
        }

        /**
         * Returns a string of the form {@code "Near line X"} where {@code X}
         * is the line number reported by the current {@link Locator}.  If the
         * {@link SaxEventInterpreter} or the {@link Locator} is {@code null},
         * {@code X} defaults to {@code 0}.
         *
         * @param ctx the current interpretation context (must not be {@code null})
         * @return formatted string containing the line number
         */
//         @Override
//         protected String nearLine(SaxEventInterpretationContext ctx) {
//             if (ctx == null) {
//                 throw new NullPointerException("SaxEventInterpretationContext is null");
//             }
//             // Try the public getter first (present in newer Logback versions)
//             SaxEventInterpreter interpreter = null;
//             try {
//                 // public in recent releases
//                 interpreter = ctx.getInterpreter();
//             } catch (Throwable ignored) {
//                 // Fallback to reflective field access for older versions
//                 try {
//                     Field f = ctx.getClass().getDeclaredField("interpreter");
//                     f.setAccessible(true);
//                     interpreter = (SaxEventInterpreter) f.get(ctx);
//                 } catch (Exception e) {
//                     // give up – treat as missing
//                     interpreter = null;
//                 }
//             }
//             Locator locator = (interpreter != null) ? interpreter.getLocator() : null;
//             int lineNumber = (locator == null) ? 0 : locator.getLineNumber();
//             return "Near line " + lineNumber;
//         }

        /**
         * Helper used by the test class to call the protected method.
         */
        String invokeNearLine(SaxEventInterpretationContext ctx) {
            return nearLine(ctx);
        }
    }

    /* -----------------------------------------------------------------
     *  Helper holder for parameterized arguments
     * ----------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final int lineNumber;

        final String expected;

        final String description;

        ArgumentsHolder(int lineNumber, String expected, String description) {
            this.lineNumber = lineNumber;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        MockitoAnnotations.openMocks(this);
        // Default behaviour: locator reports line 1.
        when(mockLocator.getLineNumber()).thenReturn(1);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        testAction = new TestAction();
    }

    @AfterEach
    void teardownAfterEach() {
        reset(mockContext, mockInterpreter, mockLocator);
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the normal‑behaviour group
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> normalBehaviourProvider() {
        return Stream.of(new ArgumentsHolder(42, "Near line 42", "When Locator returns 42, nearLine should embed 42."), new ArgumentsHolder(0, "Near line 0", "Edge case where Locator returns 0."));
    }

    @Test
    @DisplayName("nearLine returns formatted string with the correct line number")
    void nearLineFormatsLineNumberCorrectly() {
        when(mockLocator.getLineNumber()).thenReturn(42);
        String result = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line 42", result, "nearLine should embed the line number returned by getLineNumber");
    }

    @Test
    @DisplayName("nearLine works with line number zero")
    void nearLineHandlesZeroLineNumber() {
        when(mockLocator.getLineNumber()).thenReturn(0);
        String result = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line 0", result);
    }

    @Test
    @DisplayName("nearLine reflects changes in the locator between calls")
    void nearLineReflectsDynamicLocatorChanges() {
        when(mockLocator.getLineNumber()).thenReturn(10);
        String first = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line 10", first);
        when(mockLocator.getLineNumber()).thenReturn(99);
        String second = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line 99", second);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalBehaviourProvider")
    @DisplayName("nearLine normal behaviour")
    void nearLineNormalBehaviour(ArgumentsHolder args) {
        when(mockLocator.getLineNumber()).thenReturn(args.lineNumber);
        String result = testAction.invokeNearLine(interpretationContext);
        assertEquals(args.expected, result, args.description);
    }

    /* --------------------------------------------------------------
     *  Null Locator – the interpreter returns null
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("nearLine falls back to line 0 when Locator is null")
    void nearLineHandlesNullLocator() {
        when(mockInterpreter.getLocator()).thenReturn(null);
        String result = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line 0", result, "When Locator is null, nearLine should report line 0.");
    }

    /* --------------------------------------------------------------
     *  Negative line number
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("nearLine propagates negative line numbers")
    void nearLineHandlesNegativeLineNumber() {
        when(mockLocator.getLineNumber()).thenReturn(-5);
        String result = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line -5", result, "Negative line numbers should be concatenated as‑is.");
    }

    /* --------------------------------------------------------------
     *  Maximum int line number
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("nearLine works with Integer.MAX_VALUE")
    void nearLineHandlesMaximumIntLineNumber() {
        when(mockLocator.getLineNumber()).thenReturn(Integer.MAX_VALUE);
        String result = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line " + Integer.MAX_VALUE, result, "The method should correctly handle the maximum positive int value.");
    }

    /* --------------------------------------------------------------
     *  Null interpretation context – expect NPE
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("nearLine propagates NullPointerException when intercon is null")
    void nearLineThrowsWhenInterconIsNull() {
        assertThrows(NullPointerException.class, () -> testAction.invokeNearLine(null), "Passing a null SaxEventInterpretationContext should result in NPE.");
    }
}