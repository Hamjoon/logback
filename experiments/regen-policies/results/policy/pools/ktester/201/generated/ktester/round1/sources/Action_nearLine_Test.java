package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Action_nearLine_Test {

    /**
     * Mocked Logback context – not used directly by the method under test.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked interpreter that supplies a {@link Locator}.
     */
    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * Mocked SAX locator that returns a configurable line number.
     */
    @Mock
    private Locator mockLocator;

    /**
     * The interpretation context passed to {@code nearLine}.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Concrete test implementation of the abstract {@link Action}.
     */
    private TestAction testAction;

    /**
     * Helper concrete class exposing the protected {@code nearLine} method.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            // No‑op for the test
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // No‑op for the test
        }

        // Expose the protected method for testing
        String invokeNearLine(SaxEventInterpretationContext ctx) {
            return nearLine(ctx);
        }
    }

    /* --------------------------------------------------------------
     *  Helper holder for parameterized arguments
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final int lineNumber;

        final String expected;

        final String description;

        ArgumentsHolder(int lineNumber, String expected, String description) {
            this.lineNumber = lineNumber;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (handled automatically by @ExtendWith,
        // but keeping explicit for clarity when tests are run outside JUnit5).
        MockitoAnnotations.openMocks(this);
        // By default the locator will report line 1; individual tests can
        // re‑stub the mock to return other values.
        when(mockLocator.getLineNumber()).thenReturn(1);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        // Build the interpretation context with the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Instantiate the concrete Action subclass.
        testAction = new TestAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockContext, mockInterpreter, mockLocator);
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the normal‑behaviour group
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> normalBehaviourProvider() {
        return Stream.of(new ArgumentsHolder(42, "Near line 42", "When Locator returns 42, nearLine should embed 42."), new ArgumentsHolder(0, "Near line 0", "Edge case where Locator returns 0."));
    }

    @Test
    @DisplayName("nearLine returns formatted string with the correct line number")
    void nearLineFormatsLineNumberCorrectly() {
        // Arrange – make the locator report line 42.
        when(mockLocator.getLineNumber()).thenReturn(42);
        // Act
        String result = testAction.invokeNearLine(interpretationContext);
        // Assert
        assertEquals("Near line 42", result, "nearLine should embed the line number returned by getLineNumber");
    }

    @Test
    @DisplayName("nearLine works with line number zero")
    void nearLineHandlesZeroLineNumber() {
        // Arrange – line number 0 (some parsers may start counting at 0).
        when(mockLocator.getLineNumber()).thenReturn(0);
        // Act
        String result = testAction.invokeNearLine(interpretationContext);
        // Assert
        assertEquals("Near line 0", result);
    }

    @Test
    @DisplayName("nearLine reflects changes in the locator between calls")
    void nearLineReflectsDynamicLocatorChanges() {
        // First call with line 10
        when(mockLocator.getLineNumber()).thenReturn(10);
        String first = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line 10", first);
        // Change the locator to line 99 and call again
        when(mockLocator.getLineNumber()).thenReturn(99);
        String second = testAction.invokeNearLine(interpretationContext);
        assertEquals("Near line 99", second);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalBehaviourProvider")
    @DisplayName("nearLine normal behaviour")
    void nearLineNormalBehaviour(ArgumentsHolder args) {
        // Arrange – stub the locator to return the desired line number.
        when(mockLocator.getLineNumber()).thenReturn(args.lineNumber);
        // Act
        String result = testAction.invokeNearLine(interpretationContext);
        // Assert
        assertEquals(args.expected, result, args.description);
    }

    /* --------------------------------------------------------------
     *  Null Locator – the interpreter returns null
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("nearLine falls back to line 0 when Locator is null")
    void nearLineHandlesNullLocator() {
        // Arrange – interpreter returns null instead of a Locator.
        when(mockInterpreter.getLocator()).thenReturn(null);
        // Act
        String result = testAction.invokeNearLine(interpretationContext);
        // Assert – per Action#getLineNumber contract we expect 0.
        assertEquals("Near line 0", result, "When Locator is null, nearLine should report line 0.");
    }

    /* --------------------------------------------------------------
     *  Negative line number
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("nearLine propagates negative line numbers")
    void nearLineHandlesNegativeLineNumber() {
        // Arrange – stub a negative line number.
        when(mockLocator.getLineNumber()).thenReturn(-5);
        // Act
        String result = testAction.invokeNearLine(interpretationContext);
        // Assert
        assertEquals("Near line -5", result, "Negative line numbers should be concatenated as‑is.");
    }

    /* --------------------------------------------------------------
     *  Maximum int line number
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("nearLine works with Integer.MAX_VALUE")
    void nearLineHandlesMaximumIntLineNumber() {
        // Arrange – stub the maximum int value.
        when(mockLocator.getLineNumber()).thenReturn(Integer.MAX_VALUE);
        // Act
        String result = testAction.invokeNearLine(interpretationContext);
        // Assert
        assertEquals("Near line " + Integer.MAX_VALUE, result, "The method should correctly handle the maximum positive int value.");
    }

    /* --------------------------------------------------------------
     *  Null interpretation context – expect NPE
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("nearLine propagates NullPointerException when intercon is null")
    void nearLineThrowsWhenInterconIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> testAction.invokeNearLine(null), "Passing a null SaxEventInterpretationContext should result in NPE.");
    }
}
