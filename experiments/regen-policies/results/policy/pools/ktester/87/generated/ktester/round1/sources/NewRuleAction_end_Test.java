package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NewRuleAction_end_Test {

    private NewRuleAction action;

    private SaxEventInterpretationContext ec;

    @Mock
    private Context // dependency of SaxEventInterpretationContext
    mockContext;

    @Mock
    private SaxEventInterpreter // dependency of SaxEventInterpretationContext
    mockInterpreter;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of the class under test and a mock interpretation context
        action = new NewRuleAction();
        // The SaxEventInterpretationContext requires a Context and a SaxEventInterpreter.
        // Both are provided as Mockito mocks.
        ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // GIVEN: a fresh instance of the class under test
        action = new NewRuleAction();
    }

    /**
     * Scenarios from the group “End method does not modify internal state”.
     */
    Stream<Arguments> provideStateUnchangedScenarios() {
        return Stream.of(// case 1 – normal context, inError = false
        Arguments.of(new SaxEventInterpretationContext(null, null), "someElement", false, false), // case 2 – normal context, inError = true (should stay true)
        Arguments.of(new SaxEventInterpretationContext(null, null), "anotherElement", true, true), // case 3 – both parameters null, inError = false
        Arguments.of(null, null, false, false));
    }

    /**
     * Scenarios from the group “End method handles null parameters individually”.
     */
    Stream<Arguments> provideNullParameterScenarios() {
        return Stream.of(// valid context, null element name
        Arguments.of(new SaxEventInterpretationContext(null, null), null, false, false), // null context, valid element name
        Arguments.of(null, "someElement", false, false));
    }

    @Test
    @DisplayName("end(...) should complete without throwing any exception")
    void testEndDoesNotThrow() {
        // WHEN: the end method is invoked with a valid context and element name
        // THEN: no exception is thrown
        assertDoesNotThrow(() -> action.end(ec, "sampleElement"));
    }

    @ParameterizedTest(name = "[{index}] ec={0}, n={1}, initialInError={2}")
    @MethodSource("provideStateUnchangedScenarios")
    @DisplayName("end(...) must not modify inError flag and must not throw")
    void testEndDoesNotModifyInternalState(SaxEventInterpretationContext ec, String n, boolean initialInError, boolean expectedInError) {
        // GIVEN: set the internal flag to the required initial state
        action.inError = initialInError;
        // WHEN / THEN: invoking end must not throw and must leave the flag unchanged
        assertDoesNotThrow(() -> action.end(ec, n), "end() should not throw for any combination of arguments");
        assertEquals(expectedInError, action.inError, "inError flag must remain unchanged after end()");
    }

    @ParameterizedTest(name = "[{index}] ec={0}, n={1}")
    @MethodSource("provideNullParameterScenarios")
    @DisplayName("end(...) tolerates null parameters without side‑effects")
    void testEndHandlesNullParametersIndividually(SaxEventInterpretationContext ec, String n) {
        // GIVEN: ensure the flag starts as false
        action.inError = false;
        // WHEN / THEN: method should complete silently and keep inError false
        assertDoesNotThrow(() -> action.end(ec, n), "end() should handle null parameters gracefully");
        assertFalse(action.inError, "inError flag must stay false when end() receives null arguments");
    }

    @Test
    @DisplayName("Basic sanity check – end() does not throw with typical arguments")
    void testEndDoesNotThrowSimple() {
        // WHEN: call with a regular, non‑null context and element name
        // THEN: no exception is thrown
        assertDoesNotThrow(() -> action.end(new SaxEventInterpretationContext(null, null), "sampleElement"));
    }
}
