package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class NewRuleAction_finish_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    // ----- Objects under test ------------------------------------------------
    private SaxEventInterpretationContext interpretationContext;

    private NewRuleAction newRuleAction;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real interpretation context that delegates to the mocked Context/Interpreter.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Fresh instance for each test.
        newRuleAction = new NewRuleAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the finish method does not interact with the mocked dependencies.
        // If the implementation changes, this verification will highlight unintended side‑effects.
        verifyNoInteractions(mockContext, mockInterpreter);
    }

    // ----- Tests -------------------------------------------------------------
    @Test
    void finish_ShouldLeaveInErrorUnchangedAndNotInteractWithContext() {
        // Given: a newly created NewRuleAction (inError defaults to false)
        assertFalse(newRuleAction.inError, "pre‑condition: inError should be false before finish");
        // When: finish is invoked with a valid interpretation context
        newRuleAction.finish(interpretationContext);
        // Then: inError remains false and no interactions with the context's dependencies occur
        assertFalse(newRuleAction.inError, "finish should not modify inError");
        // Interaction verification is performed in @AfterEach via verifyNoInteractions
    }

    // -----------------------------------------------------------------------
    @Test
    void finish_WhenInErrorIsTrue_ShouldLeaveFlagUnchanged() throws Exception {
        // Set the package‑private field to true via reflection (demonstrates handling of private state)
        Field inErrorField = NewRuleAction.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(newRuleAction, true);
        // sanity check
        assertTrue(newRuleAction.inError, "pre‑condition: inError should be true before finish");
        // act
        newRuleAction.finish(interpretationContext);
        // assert
        assertTrue(newRuleAction.inError, "finish must not change inError when it is true");
    }

    // -----------------------------------------------------------------------
    @Test
    void finish_WithNullContext_ShouldNotThrowAndLeaveInErrorUnchanged() {
        assertDoesNotThrow(() -> newRuleAction.finish(null), "finish should tolerate a null SaxEventInterpretationContext");
        // inError stays at its default false value
        assertFalse(newRuleAction.inError, "inError must remain false after calling finish with null");
    }

    // -----------------------------------------------------------------------
    @Test
    void finish_WithMockedInterpretationContext_ShouldNotInteract() {
        // Create a mock of the interpretation context itself.
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        // act
        newRuleAction.finish(mockEc);
        // assert – verify that the mock context received no calls
        verifyNoInteractions(mockEc);
        assertFalse(newRuleAction.inError, "inError should remain false");
    }

    // -----------------------------------------------------------------------
    @Test
    void finish_CalledTwiceWhenInErrorFalse_ShouldRemainFalse() {
        // first call
        newRuleAction.finish(interpretationContext);
        // second call
        newRuleAction.finish(interpretationContext);
        assertFalse(newRuleAction.inError, "inError must stay false after multiple finish calls");
    }

    // -----------------------------------------------------------------------
    @Test
    void finish_CalledTwiceWhenInErrorTrue_ShouldRemainTrue() throws Exception {
        // set inError to true via reflection
        Field f = NewRuleAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.setBoolean(newRuleAction, true);
        assertTrue(newRuleAction.inError, "pre‑condition: inError true");
        // two successive calls
        newRuleAction.finish(interpretationContext);
        newRuleAction.finish(interpretationContext);
        assertTrue(newRuleAction.inError, "inError must stay true after multiple finish calls");
    }
}
