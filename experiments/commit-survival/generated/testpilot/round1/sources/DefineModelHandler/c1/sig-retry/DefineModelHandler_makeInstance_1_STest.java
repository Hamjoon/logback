package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link DefineModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that the static factory method returns a non‑null instance of
 * {@code DefineModelHandler} and that the internal {@code context} and {@code ic}
 * fields are correctly initialised with the arguments supplied to the method.
 *
 * The test uses reflection to access the private (or protected) fields because they are not
 * exposed through the public API.  The helper method {@code getDeclaredFieldRecursively}
 * walks the class hierarchy so that fields declared in super‑classes (e.g. {@code ContextAwareBase})
 * are also found.
 */
public class DefineModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned object must be non‑null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object must be an instance of DefineModelHandler",
                handler instanceof DefineModelHandler);

        // Use reflection to verify that the private/protected fields were set correctly

        // 1. Verify the 'context' field (may be declared in a superclass)
        Field contextField = getDeclaredFieldRecursively(DefineModelHandler.class, "context");
        contextField.setAccessible(true);
        Object contextValue = contextField.get(handler);
        assertSame("The context field should contain the Context passed to makeInstance",
                mockContext, contextValue);

        // 2. Verify the 'ic' (ModelInterpretationContext) field
        Field icField = getDeclaredFieldRecursively(DefineModelHandler.class, "ic");
        icField.setAccessible(true);
        Object icValue = icField.get(handler);
        assertSame("The ic field should contain the ModelInterpretationContext passed to makeInstance",
                mockIc, icValue);
    }

    /**
     * Walks up the class hierarchy to find a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field getDeclaredFieldRecursively(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // try superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz.getName());
    }
}
