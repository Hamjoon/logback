package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock dependency required by the constructor
    mockContext;

    // instance under test
    private PropertyModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test using the mocked Context
        handler = new PropertyModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsPropertyModelClass() {
        // given – the handler is already instantiated in @BeforeEach
        // when
        Class<PropertyModel> result = handler.getSupportedModelClass();
        // then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(PropertyModel.class, result, "getSupportedModelClass() must return PropertyModel.class");
    }

    /**
     * Verify that two consecutive calls return the exact same {@link Class} object
     * (reference equality).
     */
    @Test
    void getSupportedModelClass_returnsSameReferenceOnRepeatedCalls() {
        // when
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        // then
        assertSame(firstCall, secondCall, "Repeated invocations should return the same Class instance");
    }

    /**
     * Ensure that the fully‑qualified name of the returned class matches the expected one.
     */
    @Test
    void getSupportedModelClass_fullyQualifiedNameMatches() {
        // when
        Class<?> result = handler.getSupportedModelClass();
        // then
        assertEquals("ch.qos.logback.core.model.PropertyModel", result.getName(), "The fully‑qualified name of the returned class should match PropertyModel");
    }

    /**
     * The returned class must be assignable to {@link PropertyModel}.
     */
    @Test
    void getSupportedModelClass_isAssignableToPropertyModel() {
        // when
        Class<?> result = handler.getSupportedModelClass();
        // then
        assertTrue(PropertyModel.class.isAssignableFrom(result), "Returned class should be assignable to PropertyModel");
    }

    /**
     * The method should never throw an exception under normal conditions.
     */
    @Test
    void getSupportedModelClass_doesNotThrowException() {
        assertDoesNotThrow(() -> handler.getSupportedModelClass(), "Invoking getSupportedModelClass() must not throw any exception");
    }
}
