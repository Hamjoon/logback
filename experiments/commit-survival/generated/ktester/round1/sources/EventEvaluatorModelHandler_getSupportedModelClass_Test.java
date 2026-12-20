package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock is sufficient; no behavior needed
    mockContext;

    EventEvaluatorModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context
        handler = new EventEvaluatorModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsEventEvaluatorModelClass() {
        // GIVEN – a handler instance is already created in @BeforeEach
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(EventEvaluatorModel.class, result, "getSupportedModelClass should return EventEvaluatorModel.class");
    }

    @Test
    @DisplayName("Returned Class is assignable to EventEvaluatorModel")
    void getSupportedModelClass_isAssignableToEventEvaluatorModel() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertTrue(EventEvaluatorModel.class.isAssignableFrom(result), "The returned Class should be assignable to EventEvaluatorModel");
    }

    @Test
    @DisplayName("Returned Class has the expected fully‑qualified name")
    void getSupportedModelClass_hasExpectedFullyQualifiedName() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertEquals("ch.qos.logback.core.model.EventEvaluatorModel", result.getName(), "Fully‑qualified name of the returned Class must match the expected value");
    }

    @Test
    @DisplayName("Two consecutive calls return the same Class instance")
    void getSupportedModelClass_returnsSameInstanceOnRepeatedCalls() {
        // WHEN
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        // THEN
        assertSame(firstCall, secondCall, "Multiple invocations should return the identical Class object (reference equality)");
    }

    @Test
    @DisplayName("Unrelated class (String) is not assignable from the returned Class")
    void getSupportedModelClass_unrelatedClassNotAssignable() {
        // WHEN
        Class<?> result = handler.getSupportedModelClass();
        // THEN
        assertFalse(String.class.isAssignableFrom(result), "String.class should not be assignable from the returned Class");
    }

    @Test
    @DisplayName("Invocation never throws and never returns null")
    void getSupportedModelClass_neverThrowsAndIsNonNull() {
        // THEN – the call itself must not throw
        assertDoesNotThrow(() -> {
            // WHEN
            Class<?> result = handler.getSupportedModelClass();
            // AND – result must be non‑null
            assertNotNull(result, "Returned Class must not be null");
        }, "getSupportedModelClass() should never throw an exception");
    }
}
