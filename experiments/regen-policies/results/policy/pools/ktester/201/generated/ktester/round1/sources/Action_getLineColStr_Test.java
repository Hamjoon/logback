package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.ActionException;

@ExtendWith(MockitoExtension.class)
class Action_getLineColStr_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    SaxEventInterpretationContext mockIntercon;

    @Mock
    Locator mockLocator;

    // ----- Test subject -----------------------------------------------------
    private TestAction testAction;

    private TestInterpretationContext testIntercon;

    // ----- Helper concrete Action -------------------------------------------
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext ic, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op
        }
    }

    /**
     * A thin wrapper around {@link SaxEventInterpretationContext} that makes
     * {@code getLocator()} public so that the test can control its behaviour
     * without resorting to reflection.
     */
    private static class TestInterpretationContext extends SaxEventInterpretationContext {

        private Locator locator;

        TestInterpretationContext(Context context, SaxEventInterpreter interpreter, Locator locator) {
            super(context, interpreter);
            this.locator = locator;
        }

        // Removed @Override because the superclass does not declare this method
        public Locator getLocator() {
            return locator;
        }

        void setLocator(Locator locator) {
            this.locator = locator;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        testAction = new TestAction();
        // default locator values
        when(mockLocator.getLineNumber()).thenReturn(42);
        when(mockLocator.getColumnNumber()).thenReturn(7);
        testIntercon = new TestInterpretationContext(mockContext, mockInterpreter, mockLocator);
    }

    /**
     * Invokes the protected {@code getLineColStr} method via reflection.
     *
     * @param intercon the (mocked) interpretation context
     * @return the formatted line/column string
     * @throws Exception if reflection fails
     */
    private String invokeGetLineColStr(SaxEventInterpretationContext intercon) throws Exception {
        Method method = Action.class.getDeclaredMethod("getLineColStr", SaxEventInterpretationContext.class);
        method.setAccessible(true);
        return (String) method.invoke(testAction, intercon);
    }

    private static Stream<Arguments> normalLocatorValuesProvider() {
        return Stream.of(Arguments.of(10, 20, "line: 10, column: 20"), Arguments.of(1, 1, "line: 1, column: 1"), Arguments.of(0, 0, "line: 0, column: 0"), Arguments.of(-5, -3, "line: -5, column: -3"), Arguments.of(0, 42, "line: 0, column: 42"));
    }

    // ----- Tests -------------------------------------------------------------
    @Test
    void getLineColStr_returnsFormattedLineAndColumn() throws Exception {
        String result = invokeGetLineColStr(testIntercon);
        assertEquals("line: 42, column: 7", result, "The formatted line/column string should match the values supplied by the Locator");
    }

    @Test
    void getLineColStr_handlesNullLocatorGracefully() throws Exception {
        testIntercon.setLocator(null);
        String result = invokeGetLineColStr(testIntercon);
        assertEquals("line: -1, column: -1", result, "When the Locator is null the method should report -1 for both line and column");
    }

    // ----- Parameterized Tests ---------------------------------------------
    @ParameterizedTest(name = "{index} ⇒ line={0}, column={1}")
    @MethodSource("normalLocatorValuesProvider")
    void getLineColStr_normalLocatorValues(int line, int column, String expected) throws Exception {
        when(mockLocator.getLineNumber()).thenReturn(line);
        when(mockLocator.getColumnNumber()).thenReturn(column);
        String result = invokeGetLineColStr(testIntercon);
        assertEquals(expected, result);
    }

    @Test
    void getLineColStr_nullLocator_returnsMinusOne() throws Exception {
        testIntercon.setLocator(null);
        String result = invokeGetLineColStr(testIntercon);
        assertEquals("line: -1, column: -1", result, "When the Locator is null the method should report -1 for both line and column");
    }

    @Test
    void getLineColStr_nullInterpretationContext_throwsNPE() {
        assertThrows(NullPointerException.class, () -> invokeGetLineColStr(null), "Passing a null SaxEventInterpretationContext should raise NullPointerException");
    }

    @Test
    void getLineColStr_extremeIntegerValues() throws Exception {
        when(mockLocator.getLineNumber()).thenReturn(Integer.MAX_VALUE);
        when(mockLocator.getColumnNumber()).thenReturn(Integer.MIN_VALUE);
        String result = invokeGetLineColStr(testIntercon);
        assertEquals("line: 2147483647, column: -2147483648", result, "Extreme int values must be rendered without overflow or formatting issues");
    }

    @Test
    void getLineColStr_locatorThrowsOnLineNumber_propagatesException() {
        when(mockLocator.getLineNumber()).thenThrow(new RuntimeException("boom"));
        when(mockLocator.getColumnNumber()).thenReturn(10);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> invokeGetLineColStr(testIntercon));
        assertEquals("boom", thrown.getMessage(), "Exception from getLineNumber should propagate unchanged");
    }

    @Test
    void getLineColStr_locatorThrowsOnColumnNumber_propagatesException() {
        when(mockLocator.getLineNumber()).thenReturn(5);
        when(mockLocator.getColumnNumber()).thenThrow(new RuntimeException("oops"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> invokeGetLineColStr(testIntercon));
        assertEquals("oops", thrown.getMessage(), "Exception from getColumnNumber should propagate unchanged");
    }

    @Test
    void getLineColStr_getLocatorThrowsException_propagatesException() {
        // Create a spy so we can make getLocator() throw
        TestInterpretationContext spy = spy(testIntercon);
        when(spy.getLocator()).thenThrow(new RuntimeException("locator failure"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> invokeGetLineColStr(spy));
        assertEquals("locator failure", thrown.getMessage(), "Exception from getLocator() should propagate unchanged");
    }
}
