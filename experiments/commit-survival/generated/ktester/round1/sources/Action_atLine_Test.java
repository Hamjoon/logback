package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class Action_atLine_Test {

    private TestAction testAction;

    private SaxEventInterpretationContext mockContext;

    /**
     * Simple concrete subclass of {@link Action} used only for testing the protected method.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) {
            // No‑op – not needed for atLine tests
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            // No‑op – not needed for atLine tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        testAction = new TestAction();
        // The actual content of the context is irrelevant because we mock the static method.
        mockContext = org.mockito.Mockito.mock(SaxEventInterpretationContext.class);
        testAction = new TestAction();
    }

    /**
     * Supplies the normal test cases extracted from the JSON description.
     */
    private static Stream<Arguments> normalCases() {
        // Helper to create a mock context (content is irrelevant because we mock the static method).
        SaxEventInterpretationContext mockCtx = mock(SaxEventInterpretationContext.class);
        return Stream.of(// Typical positive line number
        Arguments.of(mockCtx, 42, "At line 42", "Typical case: positive line number should be concatenated correctly."), // Zero line number
        Arguments.of(mockCtx, 0, "At line 0", "Edge case where the line number is zero."), // Negative line number
        Arguments.of(mockCtx, -1, "At line -1", "Negative line number should be displayed as‑is."), // Null context – Logback returns -1 for unknown line
        Arguments.of(null, -1, "At line -1", "When the context is null, getLineNumber returns -1."), // Maximum int value
        Arguments.of(mockCtx, Integer.MAX_VALUE, "At line 2147483647", "Boundary case: maximum positive int value."), // Minimum int value
        Arguments.of(mockCtx, Integer.MIN_VALUE, "At line -2147483648", "Boundary case: most negative int value."), // Locator is null – still results in -1
        Arguments.of(mockCtx, -1, "At line -1", "When the context's Locator is null, fallback to -1."), // Locator provides line 123 and column 45 (column ignored)
        Arguments.of(mockCtx, 123, "At line 123", "Column information is irrelevant; only line number is used."), // Locator provides line 0 and column 99
        Arguments.of(mockCtx, 0, "At line 0", "Zero line number with non‑zero column should still be reported correctly."));
    }

    /**
     * Supplies the exception test cases extracted from the JSON description.
     */
    private static Stream<Arguments> exceptionCases() {
        // Mock context – its internal behaviour is irrelevant because we force the static method to throw.
        SaxEventInterpretationContext mockCtx = mock(SaxEventInterpretationContext.class);
        return Stream.of(Arguments.of(mockCtx, NullPointerException.class, "Locator throws NullPointerException – should propagate."), Arguments.of(mockCtx, IllegalStateException.class, "Locator.getLineNumber throws IllegalStateException – should propagate."), Arguments.of(mockCtx, RuntimeException.class, "Locator throws generic RuntimeException – should propagate."));
    }

    @Test
    void atLine_returnsCorrectMessage_givenMockedLineNumber() {
        // Arrange: mock the static method Action.getLineNumber to return a known value
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(any())).thenReturn(123);
            // Act: invoke the protected method via the concrete subclass
            String result = testAction.atLine(mockContext);
            // Assert: verify the format and the mocked line number are used
            assertEquals("At line 123", result, "The atLine method should prepend the mocked line number with the expected text.");
        }
    }

    @Test
    void atLine_handlesZeroLineNumber() {
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(any())).thenReturn(0);
            String result = testAction.atLine(mockContext);
            assertEquals("At line 0", result, "Even a line number of zero should be correctly formatted.");
        }
    }

    @Test
    void atLine_handlesNegativeLineNumber() {
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(any())).thenReturn(-5);
            String result = testAction.atLine(mockContext);
            assertEquals("At line -5", result, "Negative line numbers (though unlikely) should be displayed as‑is.");
        }
    }

    /**
     * Parameterized test that verifies {@code atLine} returns the expected
     * string for a variety of line numbers and context configurations.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCases")
    void atLine_returnsExpectedMessage(SaxEventInterpretationContext ctx, int mockedLineNumber, String expectedMessage, String description) {
        // Mock the static method to return the desired line number.
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(any())).thenReturn(mockedLineNumber);
            // Invoke the protected method via the concrete subclass.
            String result = testAction.atLine(ctx);
            // Verify the formatted message.
            assertEquals(expectedMessage, result, description);
        }
    }

    /**
     * Parameterized test that verifies unchecked exceptions thrown by the
     * static {@code getLineNumber} method are propagated unchanged.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionCases")
    void atLine_propagatesUncheckedExceptions(SaxEventInterpretationContext ctx, Class<? extends Throwable> exceptionClass, String description) {
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(any())).thenThrow(exceptionClass);
            // The exception should bubble up from atLine().
            assertThrows(exceptionClass, () -> testAction.atLine(ctx), description);
        }
    }
}
