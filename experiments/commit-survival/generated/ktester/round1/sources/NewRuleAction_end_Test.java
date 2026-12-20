package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
class NewRuleAction_end_Test {

    private NewRuleAction newRuleAction;

    @Mock
    private SaxEventInterpretationContext mockEc;

    private AutoCloseable mocksCloseable;

    /**
     * Simple custom subclass used in one of the edge‑case scenarios.
     * It overrides {@code toString()} to throw if ever called, proving that
     * {@code end} truly does not interact with the context.
     */
    private static class CustomSaxEventInterpretationContext extends SaxEventInterpretationContext {

        CustomSaxEventInterpretationContext() {
            // Pass nulls – the constructor of the superclass only needs the two
            // arguments for its internal wiring; they are not used by the
            // {@code end} method under test.
            super(null, null);
        }

        @Override
        public String toString() {
            // Throwing here would cause the test to fail if the method were used.
            throw new UnsupportedOperationException("Custom context should not be used by end()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations and the class under test.
        mocksCloseable = MockitoAnnotations.openMocks(this);
        newRuleAction = new NewRuleAction();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocksCloseable.close();
    }

    /**
     * Supplies the arguments for {@link #end_BehaviorScenarios}.
     */
    private static Stream<Arguments> behaviorCases() {
        return Stream.of(// Normal non‑null context and element name; flag stays false.
        Arguments.of(new SaxEventInterpretationContext(null, null), "someElement", false, false, "non‑null context & normal element name"), // Both parameters null; flag stays false.
        Arguments.of(null, null, false, false, "both parameters null"));
    }

    /**
     * Supplies the arguments for {@link #end_EdgeCases}.
     */
    private static Stream<Arguments> edgeCases() {
        return Stream.of(// Null context, non‑null element name.
        Arguments.of(null, "elementName", false, false, "null context, non‑null element name"), // Valid context, null element name.
        Arguments.of(new SaxEventInterpretationContext(null, null), null, false, false, "valid context, null element name"), // inError already true; should remain true.
        Arguments.of(new SaxEventInterpretationContext(null, null), "anotherElement", true, true, "pre‑set inError true, normal arguments"), // First call of two consecutive invocations.
        Arguments.of(new SaxEventInterpretationContext(null, null), "repeatCall", false, false, "first call of two consecutive invocations"), // Custom subclass of SaxEventInterpretationContext.
        Arguments.of(new CustomSaxEventInterpretationContext(), "customContext", false, false, "custom context subclass"));
    }

    @Test
    void end_ShouldExecuteWithoutException() {
        // Given
        String elementName = "someElement";
        // When / Then
        assertDoesNotThrow(() -> newRuleAction.end(mockEc, elementName));
        // No further state verification is required because the current
        // implementation of end() does not modify observable state.
    }

    /**
     * Parameterized test covering the normal behaviour scenarios.
     *
     * Each argument tuple contains:
     * <ul>
     *   <li>the {@link SaxEventInterpretationContext} instance (or {@code null})</li>
     *   <li>the element name argument (or {@code null})</li>
     *   <li>the initial value of {@code inError}</li>
     *   <li>the expected value of {@code inError} after invocation</li>
     *   <li>a short description for debugging</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("behaviorCases")
    void end_BehaviorScenarios(SaxEventInterpretationContext ec, String n, boolean preError, boolean expectedError, String description) {
        // Arrange: set the inError flag to the desired pre‑condition.
        newRuleAction.inError = preError;
        // Act & Assert: the method must not throw and must leave the flag unchanged.
        assertDoesNotThrow(() -> newRuleAction.end(ec, n), "Method should not throw for: " + description);
        assertEquals(expectedError, newRuleAction.inError, "inError flag mismatch after: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("edgeCases")
    void end_EdgeCases(SaxEventInterpretationContext ec, String n, boolean preError, boolean expectedError, String description) {
        // Arrange
        newRuleAction.inError = preError;
        // Act & Assert
        assertDoesNotThrow(() -> newRuleAction.end(ec, n), "Method should not throw for edge case: " + description);
        assertEquals(expectedError, newRuleAction.inError, "inError flag mismatch after edge case: " + description);
    }

    /**
     * Additional test to verify that two successive invocations do not modify the
     * {@code inError} flag.
     */
    @Test
    void end_TwoConsecutiveInvocations_Idempotent() {
        // Arrange
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(null, null);
        newRuleAction.inError = false;
        // First call
        assertDoesNotThrow(() -> newRuleAction.end(ec, "firstCall"));
        assertFalse(newRuleAction.inError, "inError should remain false after first call");
        // Second call
        assertDoesNotThrow(() -> newRuleAction.end(ec, "secondCall"));
        assertFalse(newRuleAction.inError, "inError should remain false after second call");
    }
}
