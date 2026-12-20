package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Action_getLineNumber_Test {

    @Mock
    Context // required for SaxEventInterpretationContext ctor
    mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Locator mockLocator;

    private static Stream<Arguments> lineNumberProvider() {
        return Stream.of(// lowest non‑negative line number some parsers use
        Arguments.of(0), // negative line number should be propagated unchanged
        Arguments.of(-1), // ensure no artificial upper bound is imposed
        Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    void shouldReturnMinusOneWhenInterpreterIsNull() {
        // given
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, null);
        // when
        int line = Action.getLineNumber(ctx);
        // then
        assertEquals(-1, line, "When the SaxEventInterpreter is null the method should return -1");
    }

    @Test
    void shouldReturnMinusOneWhenLocatorIsNull() {
        // given
        when(mockInterpreter.getLocator()).thenReturn(null);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // when
        int line = Action.getLineNumber(ctx);
        // then
        assertEquals(-1, line, "When the Locator is null the method should return -1");
        // ensure locator was queried
        verify(mockInterpreter).getLocator();
    }

    @Test
    void shouldReturnLineNumberFromLocator() {
        // given
        int expectedLine = 42;
        when(mockLocator.getLineNumber()).thenReturn(expectedLine);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // when
        int line = Action.getLineNumber(ctx);
        // then
        assertEquals(expectedLine, line, "The line number returned should match the Locator's line number");
        verify(mockInterpreter).getLocator();
        verify(mockLocator).getLineNumber();
    }

    @Test
    void shouldThrowNPEWhenContextIsNull() {
        // given a null SaxEventInterpretationContext
        SaxEventInterpretationContext nullCtx = null;
        // when / then
        assertThrows(NullPointerException.class, () -> Action.getLineNumber(nullCtx), "A null context should cause a NullPointerException");
    }

    /**
     * Parameterized test that verifies the method simply returns whatever
     * integer the {@link Locator#getLineNumber()} supplies.
     */
    @ParameterizedTest(name = "should return line number {0} from locator")
    @MethodSource("lineNumberProvider")
    void shouldReturnProvidedLineNumber(int suppliedLine) {
        // given
        when(mockLocator.getLineNumber()).thenReturn(suppliedLine);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // when
        int actual = Action.getLineNumber(ctx);
        // then
        assertEquals(suppliedLine, actual, () -> "Expected the method to return the locator's line number: " + suppliedLine);
        verify(mockInterpreter).getLocator();
        verify(mockLocator).getLineNumber();
    }

    @Test
    void shouldPropagateRuntimeExceptionFromLocator() {
        // given a locator that throws an unchecked exception
        RuntimeException boom = new RuntimeException("boom");
        when(mockLocator.getLineNumber()).thenThrow(boom);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> Action.getLineNumber(ctx), "The RuntimeException from Locator#getLineNumber() must propagate");
        assertSame(boom, thrown, "The exact exception instance should be propagated");
    }

    @Test
    void shouldPropagateRuntimeExceptionFromInterpreterRetrieval() {
        // given a context whose getSaxEventInterpreter() throws
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        RuntimeException failure = new RuntimeException("interpreter failure");
        when(ctx.getSaxEventInterpreter()).thenThrow(failure);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> Action.getLineNumber(ctx), "Exception from SaxEventInterpretationContext#getSaxEventInterpreter() must propagate");
        assertSame(failure, thrown, "The exact exception instance should be propagated");
    }

    @Test
    void shouldPropagateRuntimeExceptionFromLocatorRetrieval() {
        // given an interpreter whose getLocator() throws
        RuntimeException failure = new RuntimeException("locator failure");
        when(mockInterpreter.getLocator()).thenThrow(failure);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> Action.getLineNumber(ctx), "Exception from SaxEventInterpreter#getLocator() must propagate");
        assertSame(failure, thrown, "The exact exception instance should be propagated");
    }
}
