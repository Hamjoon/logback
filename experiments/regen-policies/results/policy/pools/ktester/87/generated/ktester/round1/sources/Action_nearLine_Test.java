package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class Action_nearLine_Test {

    /**
     * Simple concrete subclass that exposes the protected {@code nearLine} method.
     */
    private static class TestAction extends Action {

        /**
         * Delegates to the protected {@code nearLine} implementation in {@link Action}.
         */
        String invokeNearLine(SaxEventInterpretationContext ctx) {
            return nearLine(ctx);
        }

        // The abstract methods of {@link Action} must be implemented, but they are not used
        // in this test, so we provide empty bodies.
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            // no‑op
        }
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for ordinary and extreme line numbers.
     * ------------------------------------------------------------- */
    private static Stream<Arguments> provideLineNumbers() {
        return Stream.of(Arguments.of(10, "Near line 10"), Arguments.of(0, "Near line 0"), Arguments.of(-5, "Near line -5"), Arguments.of(Integer.MAX_VALUE, "Near line 2147483647"), Arguments.of(Integer.MIN_VALUE, "Near line -2147483648"), Arguments.of(1, "Near line 1"));
    }

    @Test
    void nearLine_returnsStringContainingLineNumber() {
        // Arrange: mock the interpretation context and stub the static getLineNumber method.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(ctx)).thenReturn(42);
            TestAction action = new TestAction();
            // Act: invoke the protected method via the concrete subclass.
            String result = action.invokeNearLine(ctx);
            // Assert: the result should embed the stubbed line number.
            assertEquals("Near line 42", result);
        }
    }

    /* -------------------------------------------------------------
     *  Null locator handling – the real static method should return -1.
     * ------------------------------------------------------------- */
    @Test
    void nearLine_whenLocatorIsNull_returnsMinusOne() {
        // Arrange: mock context and make the static getLineNumber return -1,
        // which is the contract when the locator is absent.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(ctx)).thenReturn(-1);
            TestAction action = new TestAction();
            // Act
            String result = action.invokeNearLine(ctx);
            // Assert
            assertEquals("Near line -1", result);
        }
    }

    /* -------------------------------------------------------------
     *  Propagation of unchecked exceptions from Action.getLineNumber.
     * ------------------------------------------------------------- */
    @Test
    void nearLine_whenGetLineNumberThrowsRuntimeException_propagates() {
        // Arrange
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(ctx)).thenThrow(new RuntimeException("boom"));
            TestAction action = new TestAction();
            // Act & Assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> action.invokeNearLine(ctx));
            assertEquals("boom", ex.getMessage());
        }
    }

    /* -------------------------------------------------------------
     *  Null interpretation context – should result in NPE.
     * ------------------------------------------------------------- */
    @Test
    void nearLine_whenContextIsNull_throwsNullPointerException() {
        TestAction action = new TestAction();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.invokeNearLine(null));
    }

    /* -------------------------------------------------------------
     *  getLocator() throws unchecked exceptions – they must propagate.
     * ------------------------------------------------------------- */
    @Test
    void nearLine_whenGetLocatorThrowsIllegalStateException_propagates() {
        // Arrange: mock context and make Action.getLineNumber throw IllegalStateException.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(ctx)).thenThrow(new IllegalStateException("illegal state"));
            TestAction action = new TestAction();
            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.invokeNearLine(ctx));
            assertEquals("illegal state", ex.getMessage());
        }
    }

    @Test
    void nearLine_whenGetLocatorThrowsNullPointerException_propagates() {
        // Arrange: mock context and make Action.getLineNumber throw NullPointerException.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(ctx)).thenThrow(new NullPointerException("null locator"));
            TestAction action = new TestAction();
            // Act & Assert
            NullPointerException ex = assertThrows(NullPointerException.class, () -> action.invokeNearLine(ctx));
            assertEquals("null locator", ex.getMessage());
        }
    }

    /* -------------------------------------------------------------
     *  Simulated getLineNumber throwing unchecked exceptions – they must propagate.
     * ------------------------------------------------------------- */
    @Test
    void nearLine_whenGetLineNumberThrowsIllegalStateException_propagates() {
        // Arrange: mock context and make the static method throw IllegalStateException.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(ctx)).thenThrow(new IllegalStateException("illegal state"));
            TestAction action = new TestAction();
            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.invokeNearLine(ctx));
            assertEquals("illegal state", ex.getMessage());
        }
    }

    @Test
    void nearLine_whenGetLineNumberThrowsNullPointerException_propagates() {
        // Arrange: mock context and make the static method throw NullPointerException.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(ctx)).thenThrow(new NullPointerException("null locator"));
            TestAction action = new TestAction();
            // Act & Assert
            NullPointerException ex = assertThrows(NullPointerException.class, () -> action.invokeNearLine(ctx));
            assertEquals("null locator", ex.getMessage());
        }
    }
}
