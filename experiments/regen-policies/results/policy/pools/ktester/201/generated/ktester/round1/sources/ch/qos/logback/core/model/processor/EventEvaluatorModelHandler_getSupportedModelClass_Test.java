package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock for the constructor dependency
    mockContext;

    // instance under test
    EventEvaluatorModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context
        handler = new EventEvaluatorModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsEventEvaluatorModelClass() {
        // When
        Class<EventEvaluatorModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(EventEvaluatorModel.class, result, "getSupportedModelClass() should return EventEvaluatorModel.class");
    }

    /**
     * Ensure that getSupportedModelClass() never returns null even when the handler's
     * internal fields (evaluator, inError) are manually altered via reflection.
     */
    @Test
    void getSupportedModelClass_nonNullReturn() throws Exception {
        // Manipulate private fields to simulate a changed internal state
        Field evaluatorField = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        // set to null explicitly
        evaluatorField.set(handler, null);
        Field inErrorField = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        // flip the flag
        inErrorField.setBoolean(handler, true);
        // When
        Class<EventEvaluatorModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "Even after internal state changes, the method must not return null");
    }

    /**
     * Invoke getSupportedModelClass() twice on the same handler instance and verify that
     * both calls return the exact same Class object (reference equality).
     */
    @Test
    void getSupportedModelClass_identityAcrossCalls() {
        // First call
        Class<EventEvaluatorModel> first = handler.getSupportedModelClass();
        // Second call
        Class<EventEvaluatorModel> second = handler.getSupportedModelClass();
        // Verify reference equality
        assertSame(first, second, "Multiple invocations on the same instance should return the identical Class object");
    }

    /**
     * Create two separate EventEvaluatorModelHandler objects and confirm that each returns
     * the identical Class object representing EventEvaluatorModel.
     */
    @Test
    void getSupportedModelClass_consistencyAcrossInstances() {
        // Second handler instance (using the same mock context)
        EventEvaluatorModelHandler anotherHandler = new EventEvaluatorModelHandler(mockContext);
        Class<EventEvaluatorModel> classFromFirst = handler.getSupportedModelClass();
        Class<EventEvaluatorModel> classFromSecond = anotherHandler.getSupportedModelClass();
        // Verify that both instances share the same Class reference
        assertSame(classFromFirst, classFromSecond, "Different handler instances should return the same Class object for the supported model");
    }

    /**
     * Call getSupportedModelClass() and assert that it completes without throwing any exception,
     * regardless of the handler's internal state.
     */
    @Test
    void getSupportedModelClass_noExceptionThrown() {
        assertDoesNotThrow(() -> {
            handler.getSupportedModelClass();
        }, "Calling getSupportedModelClass() should never throw an exception");
    }
}
