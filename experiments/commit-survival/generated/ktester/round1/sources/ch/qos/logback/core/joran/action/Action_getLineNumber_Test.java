package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Action_getLineNumber_Test {

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Locator mockLocator;

    private static Stream<org.junit.jupiter.params.provider.Arguments> numericLineNumbers() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(0, "zero should be returned unchanged"), org.junit.jupiter.params.provider.Arguments.of(-1, "negative one should be returned unchanged"), org.junit.jupiter.params.provider.Arguments.of(Integer.MAX_VALUE, "Integer.MAX_VALUE must be propagated"), org.junit.jupiter.params.provider.Arguments.of(Integer.MIN_VALUE, "Integer.MIN_VALUE must be propagated"));
    }

    @Test
    void whenInterpreterIsNull_thenReturnsMinusOne() {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(null);
        // when
        int lineNumber = Action.getLineNumber(mockInterpretationContext);
        // then
        assertEquals(-1, lineNumber, "Expected -1 when interpreter is null");
    }

    @Test
    void whenLocatorIsNull_thenReturnsMinusOne() {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(null);
        // when
        int lineNumber = Action.getLineNumber(mockInterpretationContext);
        // then
        assertEquals(-1, lineNumber, "Expected -1 when locator is null");
    }

    @Test
    void whenLocatorProvidesLineNumber_thenReturnsThatNumber() {
        // given
        int expectedLine = 42;
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenReturn(expectedLine);
        // when
        int lineNumber = Action.getLineNumber(mockInterpretationContext);
        // then
        assertEquals(expectedLine, lineNumber, "Expected line number to be returned from locator");
    }

    @ParameterizedTest(name = "when locator returns {0} → method returns {0}")
    @MethodSource("numericLineNumbers")
    void whenLocatorReturnsVariousNumbers_thenPropagates(int lineNumber, String description) {
        // given
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenReturn(lineNumber);
        // when
        int result = Action.getLineNumber(mockInterpretationContext);
        // then
        assertEquals(lineNumber, result, description);
    }

    @Test
    void whenContextIsNull_thenThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> Action.getLineNumber(null), "Passing a null context should raise NPE");
    }

    @Test
    void whenLocatorThrowsRuntimeException_thenPropagates() {
        // given
        RuntimeException runtimeEx = new RuntimeException("locator failure");
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenThrow(runtimeEx);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> Action.getLineNumber(mockInterpretationContext), "Locator RuntimeException must propagate");
        assertSame(runtimeEx, thrown, "Exact exception instance should be propagated");
    }

    @Test
    void whenInterpretationContextThrowsIllegalStateException_thenPropagates() {
        // given
        IllegalStateException ise = new IllegalStateException("interpreter acquisition failed");
        when(mockInterpretationContext.getSaxEventInterpreter()).thenThrow(ise);
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Action.getLineNumber(mockInterpretationContext), "Exception from getSaxEventInterpreter must propagate");
        assertSame(ise, thrown);
    }

    @Test
    void whenInterpreterThrowsIllegalStateExceptionOnGetLocator_thenPropagates() {
        // given
        IllegalStateException ise = new IllegalStateException("locator acquisition failed");
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenThrow(ise);
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Action.getLineNumber(mockInterpretationContext), "Exception from interpreter.getLocator must propagate");
        assertSame(ise, thrown);
    }

    @Test
    void whenLocatorThrowsIllegalArgumentException_thenPropagates() {
        // given
        IllegalArgumentException iae = new IllegalArgumentException("bad argument");
        when(mockInterpretationContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenThrow(iae);
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Action.getLineNumber(mockInterpretationContext), "Specific RuntimeException subclasses must not be swallowed");
        assertSame(iae, thrown);
    }
}
