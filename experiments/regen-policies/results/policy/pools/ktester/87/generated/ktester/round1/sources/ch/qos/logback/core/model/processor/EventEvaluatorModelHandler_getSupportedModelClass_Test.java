package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.boolex.EventEvaluator;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock Context dependency
    mockContext;

    // instance under test
    EventEvaluatorModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context.
        // The constructor is defined in the superclass (ModelHandlerBase) and
        // accepts a Context.
        handler = new EventEvaluatorModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsEventEvaluatorModelClass() {
        // When
        Class<EventEvaluatorModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(EventEvaluatorModel.class, result, "getSupportedModelClass() should return EventEvaluatorModel.class");
    }

    @Test
    void getSupportedModelClass_multipleInvocations_returnSameClassObject() {
        // First invocation
        Class<EventEvaluatorModel> first = handler.getSupportedModelClass();
        // Second invocation on the same instance
        Class<EventEvaluatorModel> second = handler.getSupportedModelClass();
        // The two Class objects must be the same (reference equality)
        assertSame(first, second, "Multiple calls should return the identical Class object");
    }

    @Test
    void getSupportedModelClass_stateIndependence_ignoresInternalFields() {
        // Manipulate the internal state of the handler.
        // The fields are package‑private, so we can set them directly.
        // Use a mock EventEvaluator instead of a raw Object to avoid
        // ClassCastException.
        handler.evaluator = mock(EventEvaluator.class);
        handler.inError = true;
        // Invoke the method after state mutation
        Class<EventEvaluatorModel> result = handler.getSupportedModelClass();
        // The result must still be the expected class, proving statelessness.
        assertEquals(EventEvaluatorModel.class, result, "Method should be stateless and ignore internal fields");
    }

    @Test
    void getSupportedModelClass_returnedClassIsAssignableToModel() {
        Class<EventEvaluatorModel> result = handler.getSupportedModelClass();
        // Verify that the returned class implements/extends Model.
        assertTrue(Model.class.isAssignableFrom(result), "Returned class should be assignable to ch.qos.logback.core.model.Model");
    }

    @Test
    void getSupportedModelClass_completesWithoutException() {
        // The method is not expected to throw any checked or unchecked exception.
        assertDoesNotThrow(() -> handler.getSupportedModelClass(), "Invocation should not throw any exception");
    }
}
