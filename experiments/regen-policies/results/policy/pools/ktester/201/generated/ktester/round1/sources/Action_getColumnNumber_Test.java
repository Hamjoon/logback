package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Action_getColumnNumber_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpretationContext mockIntercon;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Locator mockLocator;

    private DummyAction actionUnderTest;

    /**
     * Minimal concrete implementation of the abstract {@link Action}.
     */
    private static class DummyAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op
        }

        /**
         * Expose the protected method for testing.
         */
        int invokeGetColumnNumber(SaxEventInterpretationContext ctx) {
            return super.getColumnNumber(ctx);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        actionUnderTest = new DummyAction();
        // No default stubbing here – each test configures the mock as required.
    }

    private static Stream<Arguments> provideColumnNumberScenarios() {
        // Scenario 1: interpreter is null -> -1
        SaxEventInterpretationContext ctxNullInterpreter = mock(SaxEventInterpretationContext.class);
        when(ctxNullInterpreter.getSaxEventInterpreter()).thenReturn(null);
        // Scenario 2: interpreter present but locator is null -> -1
        SaxEventInterpreter interpreterWithNullLocator = mock(SaxEventInterpreter.class);
        when(interpreterWithNullLocator.getLocator()).thenReturn(null);
        SaxEventInterpretationContext ctxNullLocator = mock(SaxEventInterpretationContext.class);
        when(ctxNullLocator.getSaxEventInterpreter()).thenReturn(interpreterWithNullLocator);
        // Scenario 3: locator returns a concrete column number (e.g., 13)
        SaxEventInterpretationContext ctxWithColumn = mockContextWithLocatorReturning(13);
        return Stream.of(Arguments.of("interpreter null => -1", ctxNullInterpreter, -1), Arguments.of("locator null => -1", ctxNullLocator, -1), Arguments.of("locator column 13 => 13", ctxWithColumn, 13));
    }

    private static SaxEventInterpretationContext mockContextWithLocatorReturning(int column) {
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class, RETURNS_DEEP_STUBS);
        when(ctx.getSaxEventInterpreter().getLocator().getColumnNumber()).thenReturn(column);
        return ctx;
    }

    @Test
    void getColumnNumber_returnsMinusOne_whenInterpreterIsNull() {
        // Given: SaxEventInterpretationContext returns a null interpreter
        when(mockIntercon.getSaxEventInterpreter()).thenReturn(null);
        // When
        int result = actionUnderTest.invokeGetColumnNumber(mockIntercon);
        // Then
        assertEquals(-1, result, "Expected -1 when interpreter is null");
    }

    @Test
    void getColumnNumber_returnsMinusOne_whenLocatorIsNull() {
        // Given: interpreter is present but its locator is null
        when(mockIntercon.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(null);
        // When
        int result = actionUnderTest.invokeGetColumnNumber(mockIntercon);
        // Then
        assertEquals(-1, result, "Expected -1 when locator is null");
    }

    @Test
    void getColumnNumber_returnsLocatorColumnNumber_whenAvailable() {
        // Given: interpreter and locator are present, locator reports column 42
        when(mockIntercon.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getColumnNumber()).thenReturn(42);
        // When
        int result = actionUnderTest.invokeGetColumnNumber(mockIntercon);
        // Then
        assertEquals(42, result, "Expected column number reported by locator");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideColumnNumberScenarios")
    void getColumnNumber_variousScenarios(String description, SaxEventInterpretationContext ctx, int expected) {
        int result = actionUnderTest.invokeGetColumnNumber(ctx);
        assertEquals(expected, result, description);
    }

    @Test
    void getColumnNumber_throwsNullPointerException_whenContextIsNull() {
        SaxEventInterpretationContext nullCtx = null;
        assertThrows(NullPointerException.class, () -> actionUnderTest.invokeGetColumnNumber(nullCtx), "Passing null should result in NullPointerException");
    }

    @Test
    void getColumnNumber_propagatesException_fromGetSaxEventInterpreter() {
        when(mockIntercon.getSaxEventInterpreter()).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> actionUnderTest.invokeGetColumnNumber(mockIntercon));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getColumnNumber_propagatesException_fromGetLocator() {
        when(mockIntercon.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenThrow(new IllegalArgumentException("bad locator"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> actionUnderTest.invokeGetColumnNumber(mockIntercon));
        assertEquals("bad locator", ex.getMessage());
    }

    @Test
    void getColumnNumber_propagatesException_fromGetColumnNumber() {
        when(mockIntercon.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getColumnNumber()).thenThrow(new UnsupportedOperationException("unsupported"));
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> actionUnderTest.invokeGetColumnNumber(mockIntercon));
        assertEquals("unsupported", ex.getMessage());
    }
}
