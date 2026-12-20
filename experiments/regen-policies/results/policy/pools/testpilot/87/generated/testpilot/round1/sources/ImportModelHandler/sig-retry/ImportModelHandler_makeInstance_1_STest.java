package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImportModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler must be non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Handler should be an instance of ImportModelHandler",
                handler instanceof ImportModelHandler);

        // -----------------------------------------------------------------
        // Verify that the handler is configured for the ImportModel class.
        // The original test accessed a non‑existent field called "modelClass".
        // Instead we first try to call a public getter (if it exists) and,
        // if that fails, fall back to reflective field access that walks the
        // class hierarchy.
        // -----------------------------------------------------------------
        Class<?> modelClass = extractModelClass(handler);
        assertEquals("Handler should be configured for ImportModel",
                ImportModel.class, modelClass);
    }

    /**
     * Tries to obtain the model class that a {@link ModelHandlerBase}
     * instance is configured for.
     *
     * <p>The Logback source may expose this information either via a public
     * {@code getModelClass()} method or via a protected field named
     * {@code modelClass}. This helper abstracts over both possibilities.</p>
     *
     * @param handler the handler instance
     * @return the {@link Class} object representing the model type
     * @throws Exception if reflection fails
     */
    private static Class<?> extractModelClass(ModelHandlerBase handler) throws Exception {
        // 1. Try a public getter first – many Logback versions expose it.
        try {
            Method getter = handler.getClass().getMethod("getModelClass");
            Object result = getter.invoke(handler);
            if (result instanceof Class) {
                return (Class<?>) result;
            }
        } catch (NoSuchMethodException ignored) {
            // continue to field‑based lookup
        }

        // 2. Look for a field named "modelClass" in the class hierarchy.
        Field field = findFieldInHierarchy(handler.getClass(), "modelClass");
        if (field == null) {
            fail("Unable to locate model class information: no getter and no field named 'modelClass' found.");
        }
        field.setAccessible(true);
        Object value = field.get(handler);
        if (value instanceof Class) {
            return (Class<?>) value;
        } else {
            fail("Field 'modelClass' does not contain a Class instance.");
            return null; // unreachable
        }
    }

    /**
     * Recursively searches {@code clazz} and its super‑classes for a field
     * with the given {@code name}.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // try superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
