package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_SBTest {

    /**
     * Helper that walks the class hierarchy looking for a declared field with the given name.
     * This makes the test robust against changes in the exact class that declares the field
     * (e.g. {@code ModelHandlerBase} vs a subclass).
     */
    private static Field findFieldInHierarchy(Class<?> startClass, String fieldName) throws NoSuchFieldException {
        Class<?> clazz = startClass;
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try the superclass
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + startClass);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object must be non‑null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The Context field is defined somewhere in the inheritance hierarchy (named 'context').
        Field contextField = findFieldInHierarchy(handler.getClass(), "context");
        Object storedContext = contextField.get(handler);
        assertSame("Handler should store the supplied Context", mockContext, storedContext);
    }
}
