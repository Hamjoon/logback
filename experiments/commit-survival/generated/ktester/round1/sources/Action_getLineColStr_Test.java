package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.Attributes;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Action_getLineColStr_Test {

    /**
     * Concrete test implementation of the abstract {@link Action}.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op for test
        }
    }

    /**
     * Supplies line/column pairs together with the expected formatted string.
     * Covers positive, zero, negative, max/min int values and mixed cases.
     */
    private static Stream<Arguments> lineColumnProvider() {
        return Stream.of(// Normal positive numbers
        arguments(42, 7, "line: 42, column: 7"), // Zero values
        arguments(0, 0, "line: 0, column: 0"), // Negative numbers (edge case)
        arguments(-5, -3, "line: -5, column: -3"), // Mixed line zero / column positive
        arguments(0, 15, "line: 0, column: 15"), // Mixed line positive / column zero
        arguments(23, 0, "line: 23, column: 0"), // Maximum int values
        arguments(Integer.MAX_VALUE, Integer.MAX_VALUE, "line: 2147483647, column: 2147483647"), // Minimum int values
        arguments(Integer.MIN_VALUE, Integer.MIN_VALUE, "line: -2147483648, column: -2147483648"));
    }

    @Test
    void getLineColStr_returnsFormattedLineAndColumn() {
        // ----- GIVEN ---------------------------------------------------------
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        TestAction realAction = new TestAction();
        TestAction actionSpy = spy(realAction);
        // Stub the protected instance method getColumnNumber to return a known value.
        doReturn(42).when(actionSpy).getColumnNumber(mockContext);
        // Mock the static method Action.getLineNumber to return a known value.
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenReturn(7);
            // ----- WHEN ------------------------------------------------------
            String result = actionSpy.getLineColStr(mockContext);
            // ----- THEN ------------------------------------------------------
            assertEquals("line: 7, column: 42", result, "The formatted string should contain the stubbed line and column numbers.");
        }
    }

    @Test
    void getLineColStr_handlesZeroValues() {
        // ----- GIVEN ---------------------------------------------------------
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        TestAction actionSpy = spy(new TestAction());
        doReturn(0).when(actionSpy).getColumnNumber(mockContext);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenReturn(0);
            // ----- WHEN ------------------------------------------------------
            String result = actionSpy.getLineColStr(mockContext);
            // ----- THEN ------------------------------------------------------
            assertEquals("line: 0, column: 0", result, "Zero values should be represented correctly in the output string.");
        }
    }

    @ParameterizedTest(name = "[{index}] line={0}, column={1} → {2}")
    @MethodSource("lineColumnProvider")
    void getLineColStr_formatsVariousNumbers(int line, int column, String expected) {
        // GIVEN
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        TestAction real = new TestAction();
        TestAction spy = spy(real);
        // Stub the protected instance method getColumnNumber
        doReturn(column).when(spy).getColumnNumber(mockContext);
        // Mock the static method Action.getLineNumber
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenReturn(line);
            // WHEN
            String result = spy.getLineColStr(mockContext);
            // THEN
            assertEquals(expected, result);
        }
    }

    @Test
    void getLineColStr_handlesNullLocator_fallbackValues() {
        // GIVEN – a context whose locator is null; we simulate the fallback by
        // returning -1 from both static and instance methods.
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        TestAction spy = spy(new TestAction());
        doReturn(-1).when(spy).getColumnNumber(mockContext);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenReturn(-1);
            // WHEN
            String result = spy.getLineColStr(mockContext);
            // THEN
            assertEquals("line: -1, column: -1", result);
        }
    }

    @Test
    void getLineColStr_nullArgument_throwsNullPointerException() {
        // GIVEN
        TestAction action = new TestAction();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.getLineColStr(null), "Passing a null SaxEventInterpretationContext should result in NPE");
    }

    @Test
    void getLineColStr_overriddenGetColumnNumber_usedInResult() {
        // GIVEN – anonymous subclass overriding getColumnNumber
        Action customAction = new Action() {

            @Override
            public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
                // no‑op
            }

            @Override
            protected int getColumnNumber(SaxEventInterpretationContext intercon) {
                // custom value, ignore locator
                return 99;
            }
        };
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenReturn(10);
            // WHEN
            String result = customAction.getLineColStr(mockContext);
            // THEN
            assertEquals("line: 10, column: 99", result);
        }
    }

    @Test
    void getLineColStr_returnsDistinctStringInstances() {
        // GIVEN
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        TestAction spy = spy(new TestAction());
        doReturn(5).when(spy).getColumnNumber(mockContext);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenReturn(5);
            // WHEN – two successive calls
            String first = spy.getLineColStr(mockContext);
            String second = spy.getLineColStr(mockContext);
            // THEN – equal content but not the same reference
            assertEquals(first, second);
            assertNotSame(first, second, "Each call should produce a new String instance");
        }
    }

    @Test
    void getLineColStr_staticGetLineNumberThrows_propagatesException() {
        // GIVEN
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        TestAction spy = spy(new TestAction());
        // No stubbing of getColumnNumber – it is never reached because the static call throws.
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenThrow(new IllegalStateException("line number error"));
            // WHEN / THEN
            assertThrows(IllegalStateException.class, () -> spy.getLineColStr(mockContext), "Exception from static getLineNumber should propagate");
        }
    }

    @Test
    void getLineColStr_overriddenGetColumnNumberThrows_propagatesException() {
        // GIVEN – subclass that throws from getColumnNumber
        Action throwingAction = new Action() {

            @Override
            public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
                // no‑op
            }

            @Override
            protected int getColumnNumber(SaxEventInterpretationContext intercon) {
                throw new IllegalArgumentException("column error");
            }
        };
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenReturn(10);
            // WHEN / THEN
            assertThrows(IllegalArgumentException.class, () -> throwingAction.getLineColStr(mockContext), "Exception from overridden getColumnNumber should propagate");
        }
    }

    @Test
    void getLineColStr_locatorThrowsOnLineNumber_propagatesException() {
        // GIVEN – simulate locator throwing NPE when line number is requested.
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        TestAction spy = spy(new TestAction());
        // No stubbing of getColumnNumber – it is never called because the static call throws.
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenThrow(new NullPointerException("locator NPE"));
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> spy.getLineColStr(mockContext));
        }
    }

    @Test
    void getLineColStr_locatorThrowsOnColumnNumber_propagatesException() {
        // GIVEN – subclass that delegates to super but we force the protected method
        // to throw via a spy.
        TestAction real = new TestAction();
        TestAction spy = spy(real);
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        // Force getColumnNumber to throw
        doThrow(new IllegalStateException("column locator error")).when(spy).getColumnNumber(mockContext);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockContext)).thenReturn(10);
            // WHEN / THEN
            assertThrows(IllegalStateException.class, () -> spy.getLineColStr(mockContext));
        }
    }
}
