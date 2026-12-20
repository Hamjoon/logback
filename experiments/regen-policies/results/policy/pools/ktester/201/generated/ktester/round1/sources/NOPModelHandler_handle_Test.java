package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NOPModelHandler_handle_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context // injected by Mockito
    mockContext;

    // created manually in @BeforeEach
    Model mockModel;

    // real instance, uses mockContext
    ModelInterpretationContext mic;

    // instance under test
    NOPModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model mock for each test.
        mockModel = mock(Model.class);
        // Build a real ModelInterpretationContext that uses the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
        // Instantiate the class under test with the same mocked Context.
        handler = new NOPModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references (helps GC in large test suites).
        mockModel = null;
        mic = null;
        handler = null;
    }

    // -----------------------------------------------------------------------
    @Test
    void handle_ShouldDoNothingAndNotInteractWithModelOrContext() {
        // When: the handle method is invoked
        assertDoesNotThrow(() -> handler.handle(mic, mockModel));
        // Then: there must be no interaction with the supplied Model instance.
        verifyNoInteractions(mockModel);
        // And: the handler must not have called any method on the Context.
        // Since Context is a mock, we can verify that no method was invoked.
        verifyNoInteractions(mockContext);
    }

    /**
     * interpretationContext is null while model is a mock.
     * The method must not throw and must not touch the model mock.
     */
    @Test
    void handle_NullInterpretationContext_NoExceptionNoInteractionWithModel() {
        // When: handle is called with a null interpretation context
        assertDoesNotThrow(() -> handler.handle(null, mockModel));
        // Then: the model mock must remain untouched.
        verifyNoInteractions(mockModel);
        // Context is null, so there is nothing to verify on it.
        verifyNoInteractions(mockContext);
    }

    /**
     * model is null while interpretationContext is a mock.
     * The method must not throw and must not call any method on the interpretation context mock.
     */
    @Test
    void handle_NullModel_NoExceptionNoInteractionWithInterpretationContext() {
        // Create a mock for ModelInterpretationContext instead of using the real one.
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        // When: handle is called with a null model
        assertDoesNotThrow(() -> handler.handle(mockMic, null));
        // Then: the interpretation context mock must remain untouched.
        verifyNoInteractions(mockMic);
        // Context itself should also stay untouched.
        verifyNoInteractions(mockContext);
    }

    /**
     * Both arguments are null.
     * The method must handle nulls gracefully and must not throw any exception.
     */
    @Test
    void handle_BothNull_NoException() {
        // When: both arguments are null
        assertDoesNotThrow(() -> handler.handle(null, null));
        // No interactions to verify because there are no non‑null collaborators.
        verifyNoInteractions(mockContext);
    }
}
