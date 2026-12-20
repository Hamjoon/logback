package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NewRuleAction_finish_Test {

    private NewRuleAction action;

    @Mock
    private SaxEventInterpretationContext mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        action = new NewRuleAction();
    }

    @Test
    void finish_ShouldCompleteWithoutExceptionAndLeaveInErrorUnchanged() {
        // Given: a NewRuleAction instance with default state (inError == false)
        assertFalse(action.inError, "Pre‑condition: inError should be false before invoking finish");
        // When: finish is called with a (mocked) SaxEventInterpretationContext
        action.finish(mockContext);
        // Then: no exception is thrown and the inError flag remains unchanged
        assertFalse(action.inError, "finish should not modify the inError flag");
    }

    @Test
    void finish_ShouldCompleteWithoutExceptionAndLeaveInErrorUnchanged_WhenInErrorFalse() {
        // Pre‑condition: default state (inError == false)
        assertFalse(action.inError, "Pre‑condition: inError should be false before invoking finish");
        // When: finish is called with a (mocked) context
        action.finish(mockContext);
        // Then: no exception is thrown and the flag stays false
        assertFalse(action.inError, "finish must not modify the inError flag when it is false");
    }

    @Test
    void finish_ShouldCompleteWithoutExceptionAndLeaveInErrorUnchanged_WhenInErrorTrue() {
        // Arrange: manually set the flag to true
        action.inError = true;
        assertTrue(action.inError, "Pre‑condition: inError should be true before invoking finish");
        // When: finish is called
        action.finish(mockContext);
        // Then: the flag remains true
        assertTrue(action.inError, "finish must not modify the inError flag when it is true");
    }

    @Test
    void finish_ShouldHandleNullContextGracefully() {
        // Pre‑condition: default state
        assertFalse(action.inError, "Pre‑condition: inError should be false before invoking finish");
        // When: finish is called with a null argument
        // (the method does not dereference the argument, so this is safe)
        action.finish(null);
        // Then: no exception and flag unchanged
        assertFalse(action.inError, "finish must leave inError unchanged when context is null");
    }

    @Test
    void finish_Twice_ShouldRemainIdempotent_WhenInErrorFalse() {
        // Pre‑condition
        assertFalse(action.inError, "Pre‑condition: inError should be false before first call");
        // First invocation
        action.finish(mockContext);
        assertFalse(action.inError, "After first call, inError must stay false");
        // Second invocation
        action.finish(mockContext);
        assertFalse(action.inError, "After second call, inError must still stay false");
    }

    @Test
    void finish_Twice_ShouldRemainIdempotent_WhenInErrorTrue() {
        // Arrange: set flag to true before any call
        action.inError = true;
        assertTrue(action.inError, "Pre‑condition: inError should be true before first call");
        // First invocation
        action.finish(mockContext);
        assertTrue(action.inError, "After first call, inError must stay true");
        // Second invocation
        action.finish(mockContext);
        assertTrue(action.inError, "After second call, inError must still stay true");
    }
}
