package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class NewRuleAction_finish_Test {

    // Mocks for the dependencies required by SaxEventInterpretationContext
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    private NewRuleAction action;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (handled automatically by MockitoExtension,
        // but explicit call makes the intent clear if the extension is removed)
        MockitoAnnotations.openMocks(this);
        // Create the interpretation context using the mocked dependencies
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Instantiate the class under test
        action = new NewRuleAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mocks to avoid interaction leakage between tests
        reset(mockContext, mockInterpreter);
    }

    /**
     * Uses reflection to set the {@code inError} field of {@link NewRuleAction}.
     *
     * @param target the action instance
     * @param value  the value to set
     * @throws Exception if reflection fails
     */
    private static void setInErrorViaReflection(NewRuleAction target, boolean value) throws Exception {
        Field field = NewRuleAction.class.getDeclaredField("inError");
        field.setAccessible(true);
        field.setBoolean(target, value);
    }

    @Test
    void finishShouldLeaveInErrorUnchangedWhenNoExceptionOccurs() {
        // given: a fresh NewRuleAction instance (inError defaults to false)
        // when: finish is invoked with a valid interpretation context
        action.finish(interpretationContext);
        // then: the inError flag should still be false
        assertFalse(action.inError, "inError should remain false after a successful finish call");
    }

    @Test
    void finishShouldNotThrowWhenContextIsNull() {
        // given: a null context (edge case)
        // when / then: no exception should be thrown
        assertDoesNotThrow(() -> action.finish(null), "finish should gracefully handle a null SaxEventInterpretationContext");
    }

    @Test
    void finishShouldLeaveInErrorUnchangedWhenAlreadyTrue() throws Exception {
        // given: an action whose inError flag has been manually set to true
        setInErrorViaReflection(action, true);
        assertTrue(action.inError, "pre‑condition: inError must be true");
        // when: finish is called
        action.finish(interpretationContext);
        // then: the flag stays true (method does not reset it)
        assertTrue(action.inError, "inError should stay true after finish when it was already true");
    }

    @Test
    void finishShouldNotInteractWithContextOrInterpreter() {
        // given: a fresh action and a fresh context (no prior interactions)
        // when: finish is called
        action.finish(interpretationContext);
        // then: verify that the context and interpreter were not touched
        verifyNoInteractions(mockContext, mockInterpreter);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(booleans = { true, false })
    void finishShouldHandleNullAndNonNullContext(Boolean dummy) {
        // This test is deliberately simple – it only asserts that no exception is thrown
        // for both a null argument and a normal (non‑null) argument.
        // The dummy boolean is used only to create a second execution path for the
        // non‑null case; its value is irrelevant.
        // when / then: no exception should be thrown
        assertDoesNotThrow(() -> {
            if (dummy == null) {
                action.finish(null);
            } else {
                action.finish(interpretationContext);
            }
        }, "finish must gracefully handle both null and non‑null contexts");
    }
}
