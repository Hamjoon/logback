package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Action_getLineColStr_Test {

    /**
     * Mocked interpretation context used in every test case.
     */
    @Mock
    SaxEventInterpretationContext mockInterpretationContext;

    /**
     * Mocked locator that supplies line/column numbers.
     */
    @Mock
    Locator mockLocator;

    private ConcreteAction actionUnderTest;

    private ConcreteAction defaultAction;

    /**
     * Real interpretation context – we use the real class because the
     * {@code getLocator()} method is not part of the mocked interface in the
     * test classpath. The context allows us to set a locator (or leave it
     * {@code null}) via {@code setLocator(...)}.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * A tiny concrete {@link Action} implementation needed to instantiate the
     * abstract class.
     */
    private static class ConcreteAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            // no‑op for this test suite
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            // no‑op for this test suite
        }
    }

    /* --------------------------------------------------------------
     *  Helper holder for parameterised arguments
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final int line;

        final int column;

        final String expected;

        ArgumentsHolder(int line, int column, String expected) {
            this.line = line;
            this.column = column;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "line=" + line + ", column=" + column;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise the concrete Action instances
        actionUnderTest = new ConcreteAction();
        defaultAction = new ConcreteAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // reset the mocks so that stubbing from one test does not leak into another
        reset(mockLocator, mockInterpretationContext);
    }

    /**
     * Arguments for the standard, mixed‑zero, and extreme‑numeric groups.
     */
    private static Stream<ArgumentsHolder> standardCases() {
        return Stream.of(// group: Action#getLineColStr – standard positive values
        new ArgumentsHolder(10, 5, "line: 10, column: 5"), // group: Action#getLineColStr – zero values
        new ArgumentsHolder(0, 0, "line: 0, column: 0"), // group: Action#getLineColStr – mixed zero/positive (line=0, column=123)
        new ArgumentsHolder(0, 123, "line: 0, column: 123"), // group: Action#getLineColStr – mixed zero/positive (line=456, column=0)
        new ArgumentsHolder(456, 0, "line: 456, column: 0"), // group: Action#getLineColStr – extreme numeric values (MAX_VALUE)
        new ArgumentsHolder(Integer.MAX_VALUE, Integer.MAX_VALUE, "line: " + Integer.MAX_VALUE + ", column: " + Integer.MAX_VALUE), // group: Action#getLineColStr – extreme numeric values (MIN_VALUE)
        new ArgumentsHolder(Integer.MIN_VALUE, Integer.MIN_VALUE, "line: " + Integer.MIN_VALUE + ", column: " + Integer.MIN_VALUE));
    }

//     @Test
//     void getLineColStr_returnsFormattedLineAndColumn() {
//         // GIVEN – a locator that reports line 10 and column 20
//         when(mockLocator.getLineNumber()).thenReturn(10);
//         when(mockLocator.getColumnNumber()).thenReturn(20);
//         when(mockInterpretationContext.getLocator()).thenReturn(mockLocator);
//         // WHEN – the method under test is invoked
//         String result = actionUnderTest.getLineColStr(mockInterpretationContext);
//         // THEN – the result should contain the expected values
//         assertEquals("line: 10, column: 20", result);
//     }

//     @Test
//     void getLineColStr_handlesZeroValues() {
//         // GIVEN – a locator that reports line 0 and column 0 (possible for some parsers)
//         when(mockLocator.getLineNumber()).thenReturn(0);
//         when(mockLocator.getColumnNumber()).thenReturn(0);
//         when(mockInterpretationContext.getLocator()).thenReturn(mockLocator);
//         // WHEN
//         String result = actionUnderTest.getLineColStr(mockInterpretationContext);
//         // THEN
//         assertEquals("line: 0, column: 0", result);
//     }

//     @Test
//     void getLineColStr_dealsWithNullLocatorGracefully() {
//         // GIVEN – the context returns a null locator (defensive programming)
//         when(mockInterpretationContext.getLocator()).thenReturn(null);
//         // WHEN – the method is called; the implementation of Action#getLineNumber
//         // and getColumnNumber returns -1 when the locator is null (as per Logback source).
//         String result = actionUnderTest.getLineColStr(mockInterpretationContext);
//         // THEN – we expect the default values (-1) to appear in the string.
//         assertEquals("line: -1, column: -1", result);
//     }

//     @ParameterizedTest(name = "line={0}, column={1} → \"{2}\"")
//     @MethodSource("standardCases")
//     void getLineColStr_variousValues(ArgumentsHolder holder) {
//         // GIVEN – locator returns the supplied line/column numbers
//         when(mockLocator.getLineNumber()).thenReturn(holder.line);
//         when(mockLocator.getColumnNumber()).thenReturn(holder.column);
//         when(mockInterpretationContext.getLocator()).thenReturn(mockLocator);
//         // WHEN
//         String result = defaultAction.getLineColStr(mockInterpretationContext);
//         // THEN
//         assertEquals(holder.expected, result);
//     }

//     @Test
//     void getLineColStr_nullLocator_returnsMinusOneForBoth() {
//         // GIVEN – context returns a null locator
//         when(mockInterpretationContext.getLocator()).thenReturn(null);
//         // WHEN
//         String result = defaultAction.getLineColStr(mockInterpretationContext);
//         // THEN – Logback's implementation returns -1 for missing locator
//         assertEquals("line: -1, column: -1", result);
//     }

//     @Test
//     void getLineColStr_nullLocator_columnFromLocatorIgnored() {
//         // GIVEN – context returns null locator; we also stub a column on the mock locator
//         // (should not be consulted because the locator itself is null)
//         when(mockInterpretationContext.getLocator()).thenReturn(null);
//         // irrelevant
//         when(mockLocator.getColumnNumber()).thenReturn(3);
//         // WHEN
//         String result = defaultAction.getLineColStr(mockInterpretationContext);
//         // THEN
//         assertEquals("line: -1, column: -1", result);
//     }

//     @Test
//     void getLineColStr_overriddenColumnNumber_usedInsteadOfLocator() {
//         // GIVEN – locator provides line 15, column 20, but Action overrides column to 999
//         when(mockLocator.getLineNumber()).thenReturn(15);
//         when(mockLocator.getColumnNumber()).thenReturn(20);
//         when(mockInterpretationContext.getLocator()).thenReturn(mockLocator);
//         Action action = new Action() {
// 
//             @Override
//             public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
//             }
// 
//             @Override
//             public void end(SaxEventInterpretationContext intercon, String name) {
//             }
// 
//             @Override
//             protected int getColumnNumber(SaxEventInterpretationContext intercon) {
//                 // forced value
//                 return 999;
//             }
//         };
//         // WHEN
//         String result = action.getLineColStr(mockInterpretationContext);
//         // THEN
//         assertEquals("line: 15, column: 999", result);
//     }

//     @Test
//     void getLineColStr_overriddenColumnNumber_withNullLocator() {
//         // GIVEN – null locator (line becomes -1) and overridden column = -999
//         when(mockInterpretationContext.getLocator()).thenReturn(null);
//         Action action = new Action() {
// 
//             @Override
//             public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
//             }
// 
//             @Override
//             public void end(SaxEventInterpretationContext intercon, String name) {
//             }
// 
//             @Override
//             protected int getColumnNumber(SaxEventInterpretationContext intercon) {
//                 return -999;
//             }
//         };
//         // WHEN
//         String result = action.getLineColStr(mockInterpretationContext);
//         // THEN
//         assertEquals("line: -1, column: -999", result);
//     }

//     @Test
//     void getLineColStr_overriddenColumnNumber_throwsException_propagates() {
//         // GIVEN – locator returns normal line/column, but getColumnNumber throws
//         when(mockLocator.getLineNumber()).thenReturn(10);
//         when(mockLocator.getColumnNumber()).thenReturn(5);
//         when(mockInterpretationContext.getLocator()).thenReturn(mockLocator);
//         Action action = new Action() {
// 
//             @Override
//             public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
//             }
// 
//             @Override
//             public void end(SaxEventInterpretationContext intercon, String name) {
//             }
// 
//             @Override
//             protected int getColumnNumber(SaxEventInterpretationContext intercon) {
//                 throw new IllegalStateException("forced");
//             }
//         };
//         // WHEN / THEN – the exception should bubble up unchanged
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.getLineColStr(mockInterpretationContext));
//         assertEquals("forced", ex.getMessage());
//     }

//     @Test
//     void getLineColStr_locatorLineNumberThrows_propagatesException() {
//         // GIVEN – locator throws IllegalStateException when getLineNumber() is called
//         when(mockLocator.getLineNumber()).thenThrow(new IllegalStateException("line failure"));
//         // column stub (should never be consulted)
//         when(mockLocator.getColumnNumber()).thenReturn(5);
//         when(mockInterpretationContext.getLocator()).thenReturn(mockLocator);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> defaultAction.getLineColStr(mockInterpretationContext));
//         assertEquals("line failure", ex.getMessage());
//     }

//     @Test
//     void getLineColStr_locatorLineNumberThrowsRuntimeException_columnNotInvoked() {
//         // GIVEN – line number throws RuntimeException; column would throw if called
//         when(mockLocator.getLineNumber()).thenThrow(new RuntimeException("boom"));
//         when(mockLocator.getColumnNumber()).thenThrow(new IllegalArgumentException("should not reach"));
//         when(mockInterpretationContext.getLocator()).thenReturn(mockLocator);
//         // WHEN / THEN – RuntimeException propagates, column exception never observed
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> defaultAction.getLineColStr(mockInterpretationContext));
//         assertEquals("boom", ex.getMessage());
//     }

    @Test
    void getLineColStr_nullInterpretationContext_throwsNullPointerException() {
        // GIVEN – a null argument
        SaxEventInterpretationContext nullContext = null;
        // WHEN / THEN – NPE is expected because the method dereferences the argument
        assertThrows(NullPointerException.class, () -> defaultAction.getLineColStr(nullContext));
    }
}