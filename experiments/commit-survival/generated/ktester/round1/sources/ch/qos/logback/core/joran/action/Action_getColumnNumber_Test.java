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
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Action_getColumnNumber_Test {

    private TestAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Locator mockLocator;

    @Mock
    private Context // required only if a real SaxEventInterpretationContext is created
    mockContext;

    /**
     * Concrete subclass that simply forwards the protected method.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            // no‑op for testing
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            // no‑op for testing
        }

        /**
         * Public wrapper used by the test cases.
         */
        int callGetColumnNumber(SaxEventInterpretationContext intercon) {
            return super.getColumnNumber(intercon);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the concrete Action implementation.
        action = new TestAction();
    }

    private static Stream<Arguments> provideColumnNumbers() {
        return Stream.of(// normal positive
        Arguments.of(7), // edge: first column
        Arguments.of(0), // negative (no validation)
        Arguments.of(-5), // max int
        Arguments.of(Integer.MAX_VALUE), // min int
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void getColumnNumber_returnsMinusOne_whenInterpreterIsNull() {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(null);
        // when
        int column = action.callGetColumnNumber(mockInterpretationContext);
        // then
        assertEquals(-1, column, "Expected -1 when the interpreter is null");
    }

    @Test
    void getColumnNumber_returnsMinusOne_whenLocatorIsNull() {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(null);
        // when
        int column = action.callGetColumnNumber(mockInterpretationContext);
        // then
        assertEquals(-1, column, "Expected -1 when the locator is null");
    }

    @Test
    void getColumnNumber_returnsLocatorColumnNumber_whenAvailable() {
        // given
        final int expectedColumn = 42;
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getColumnNumber()).thenReturn(expectedColumn);
        // when
        int column = action.callGetColumnNumber(mockInterpretationContext);
        // then
        assertEquals(expectedColumn, column, "Expected column number from the locator");
    }

    @ParameterizedTest(name = "Locator returns column {0}")
    @MethodSource("provideColumnNumbers")
    void getColumnNumber_propagatesVariousColumnValues(int columnValue) {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getColumnNumber()).thenReturn(columnValue);
        // when
        int column = action.callGetColumnNumber(mockInterpretationContext);
        // then
        assertEquals(columnValue, column, "Expected the exact column value returned by the locator");
    }

    @Test
    void getColumnNumber_throwsNullPointerException_whenInterpretationContextIsNull() {
        // when / then
        assertThrows(NullPointerException.class, () -> action.callGetColumnNumber(null), "Calling with a null SaxEventInterpretationContext should throw NPE");
    }

    @Test
    void getColumnNumber_propagatesRuntimeException_fromInterpreterGetLocator() {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenThrow(new RuntimeException("boom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.callGetColumnNumber(mockInterpretationContext));
        assertEquals("boom", ex.getMessage(), "Exception message should be propagated unchanged");
    }

    @Test
    void getColumnNumber_propagatesRuntimeException_fromInterpretationContextGetInterpreter() {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenThrow(new RuntimeException("interpreterBoom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.callGetColumnNumber(mockInterpretationContext));
        assertEquals("interpreterBoom", ex.getMessage(), "Exception from getSaxEventInterpreter() should propagate");
    }

    @Test
    void getColumnNumber_propagatesRuntimeException_fromLocatorGetColumnNumber() {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getColumnNumber()).thenThrow(new RuntimeException("columnBoom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.callGetColumnNumber(mockInterpretationContext));
        assertEquals("columnBoom", ex.getMessage(), "Exception from getColumnNumber() should propagate");
    }
}
