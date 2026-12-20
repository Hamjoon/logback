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
    Context // Mockito will provide a mock Context instance
    mockContext;

    PropertyModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create the handler under test using the mocked Context
        handler = new PropertyModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsPropertyModelClass() {
        // Given – the handler has been instantiated in @BeforeEach
        // When
        Class<PropertyModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(PropertyModel.class, result, "PropertyModelHandler should support PropertyModel.class");
    }

    /**
     * Create two separate {@link PropertyModelHandler} instances and ensure
     * that both return the identical {@link Class} object.
     */
    @Test
    void getSupportedModelClass_multipleInstances_returnIdenticalClassObject() {
        // Given two distinct handler instances
        PropertyModelHandler handler1 = new PropertyModelHandler(mockContext);
        PropertyModelHandler handler2 = new PropertyModelHandler(mockContext);
        // When
        Class<PropertyModel> class1 = handler1.getSupportedModelClass();
        Class<PropertyModel> class2 = handler2.getSupportedModelClass();
        // Then
        assertSame(class1, class2, "Both instances should return the same Class object (identical reference)");
    }

    /**
     * Ensure that the class returned by {@code getSupportedModelClass()} is
     * assignable to {@link PropertyModel}.
     */
    @Test
    void getSupportedModelClass_assignableToPropertyModel() {
        // When
        Class<?> returnedClass = handler.getSupportedModelClass();
        // Then
        assertTrue(PropertyModel.class.isAssignableFrom(returnedClass), "Returned class should be assignable to PropertyModel");
    }

    /**
     * Verify that the method never returns {@code null}.
     */
    @Test
    void getSupportedModelClass_notNull() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "getSupportedModelClass() must not return null");
    }
}
