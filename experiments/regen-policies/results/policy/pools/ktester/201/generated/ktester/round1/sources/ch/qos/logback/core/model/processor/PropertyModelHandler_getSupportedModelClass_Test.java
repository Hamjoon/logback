package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_getSupportedModelClass_Test {

    @Mock
    private Context mockContext;

    private PropertyModelHandler handler;

    /**
     * Concrete subclass that does not override {@code getSupportedModelClass}.
     * Provides a public delegating method to expose the protected behaviour.
     */
    static class SubPropertyModelHandler extends PropertyModelHandler {

        SubPropertyModelHandler(Context ctx) {
            super(ctx);
        }

        /**
         * Exposes the protected method for testing.
         */
        public Class<PropertyModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mock Context is injected by MockitoExtension
        handler = new PropertyModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the handler reference; Mockito will reset the mock automatically
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsPropertyModelClass() {
        // When
        Class<PropertyModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(PropertyModel.class, result, "getSupportedModelClass() should return PropertyModel.class");
    }

    @Test
    @DisplayName("Returned Class object is not null")
    void getSupportedModelClass_notNull() {
        Class<?> result = handler.getSupportedModelClass();
        assertNotNull(result, "The returned Class object must not be null");
    }

    @Test
    @DisplayName("Returned Class is assignable to PropertyModel")
    void getSupportedModelClass_assignableToPropertyModel() {
        Class<?> result = handler.getSupportedModelClass();
        assertTrue(PropertyModel.class.isAssignableFrom(result), "Returned class should be assignable to PropertyModel");
    }

    @Test
    @DisplayName("Returned Class is not assignable from unrelated type (String)")
    void getSupportedModelClass_negativeAssignability() {
        Class<?> result = handler.getSupportedModelClass();
        assertFalse(result.isAssignableFrom(String.class), "PropertyModel should not be assignable from String.class");
    }

    @Test
    @DisplayName("Returned Class has the expected fully‑qualified name")
    void getSupportedModelClass_fullyQualifiedName() {
        Class<?> result = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.PropertyModel", result.getName(), "Fully‑qualified class name should match the expected model class");
    }

    @Test
    @DisplayName("Repeated calls return the same Class instance")
    void getSupportedModelClass_multipleCalls_sameInstance() {
        Class<?> first = handler.getSupportedModelClass();
        Class<?> second = handler.getSupportedModelClass();
        assertSame(first, second, "Multiple invocations should return the identical Class object (==)");
    }

    @Test
    @DisplayName("Reflection can invoke the protected getSupportedModelClass method")
    void getSupportedModelClass_reflectionInvocation() throws Exception {
        // Locate the protected method via reflection
        Method method = PropertyModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        // Invoke on the existing handler instance
        @SuppressWarnings("unchecked")
        Class<PropertyModel> result = (Class<PropertyModel>) method.invoke(handler);
        // Verify the result
        assertEquals(PropertyModel.class, result, "Reflection invocation should return PropertyModel.class");
    }

    @Test
    @DisplayName("Subclass inherits getSupportedModelClass correctly")
    void getSupportedModelClass_subclassInheritance() {
        SubPropertyModelHandler subHandler = new SubPropertyModelHandler(mockContext);
        Class<PropertyModel> result = subHandler.exposeSupportedModelClass();
        assertEquals(PropertyModel.class, result, "Subclass should inherit the same supported model class");
    }
}
