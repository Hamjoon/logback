package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Action_getLineNumber_Test {

    @Mock
    SaxEventInterpretationContext mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Locator mockLocator;

    private static Stream<Arguments> provideLocatorLineNumbers() {
        return Stream.of(// typical positive line number
        Arguments.of(42), // zero is a legitimate value
        Arguments.of(0), // negative values are allowed by the API
        Arguments.of(-5), // extreme positive value
        Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    void getLineNumber_returnsMinusOne_whenInterpreterIsNull() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenReturn(null);
        // when
        int lineNumber = Action.getLineNumber(mockContext);
        // then
        assertEquals(-1, lineNumber, "Expected -1 when SaxEventInterpreter is null");
    }

    @Test
    void getLineNumber_returnsMinusOne_whenLocatorIsNull() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(null);
        // when
        int lineNumber = Action.getLineNumber(mockContext);
        // then
        assertEquals(-1, lineNumber, "Expected -1 when Locator is null");
    }

    @Test
    void getLineNumber_returnsLocatorLineNumber_whenAvailable() {
        // given
        int expectedLine = 42;
        when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenReturn(expectedLine);
        // when
        int lineNumber = Action.getLineNumber(mockContext);
        // then
        assertEquals(expectedLine, lineNumber, "Expected line number from Locator");
        // Verify interaction order (optional but clarifies intent)
        verify(mockContext).getSaxEventInterpreter();
        verify(mockInterpreter).getLocator();
        verify(mockLocator).getLineNumber();
    }

    @ParameterizedTest(name = "[{index}] Locator line number = {0}")
    @MethodSource("provideLocatorLineNumbers")
    void getLineNumber_forVariousLocatorValues_returnsExactValue(int locatorValue) {
        // given
        when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenReturn(locatorValue);
        // when
        int lineNumber = Action.getLineNumber(mockContext);
        // then
        assertEquals(locatorValue, lineNumber, "Method should forward the exact line number supplied by the Locator");
    }

    @Test
    void getLineNumber_throwsNullPointerException_whenInterconIsNull() {
        // when / then
        assertThrows(NullPointerException.class, () -> Action.getLineNumber(null), "Passing a null SaxEventInterpretationContext should throw NPE");
    }

    @Test
    void getLineNumber_propagatesRuntimeException_fromInterpreterLookup() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenThrow(new RuntimeException("interpreter failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Action.getLineNumber(mockContext));
        assertEquals("interpreter failure", ex.getMessage());
    }

    @Test
    void getLineNumber_propagatesIllegalStateException_fromInterpreterLookup() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenThrow(new IllegalStateException("illegal state"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Action.getLineNumber(mockContext));
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void getLineNumber_propagatesRuntimeException_fromLocatorLookup() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenThrow(new RuntimeException("locator failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Action.getLineNumber(mockContext));
        assertEquals("locator failure", ex.getMessage());
    }

    @Test
    void getLineNumber_propagatesIllegalArgumentException_fromLocatorLookup() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenThrow(new IllegalArgumentException("bad locator"));
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Action.getLineNumber(mockContext));
        assertEquals("bad locator", ex.getMessage());
    }

    @Test
    void getLineNumber_propagatesRuntimeException_fromLocatorGetLineNumber() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenThrow(new RuntimeException("line number failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Action.getLineNumber(mockContext));
        assertEquals("line number failure", ex.getMessage());
    }

    @Test
    void getLineNumber_propagatesIllegalStateException_fromLocatorGetLineNumber() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenThrow(new IllegalStateException("illegal state line"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Action.getLineNumber(mockContext));
        assertEquals("illegal state line", ex.getMessage());
    }

    @Test
    void getLineNumber_returnsMinusOne_whenLocatorReturnsMinusOne() {
        // given
        when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getLineNumber()).thenReturn(-1);
        // when
        int lineNumber = Action.getLineNumber(mockContext);
        // then
        assertEquals(-1, lineNumber, "Method must forward -1 from Locator unchanged (even though -1 also signals unknown)");
    }
}
