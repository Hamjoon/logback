package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThenModelHandler_makeInstance_1_SBTest {

    /**
     * Helper that walks the class hierarchy to find a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz.getName());
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is not null and of the expected type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The Context field may be declared in a superclass, so we search the hierarchy.
        Field contextField = findFieldInHierarchy(ThenModelHandler.class, "context");
        Object actualContext = contextField.get(handler);
        assertSame("Handler should retain the supplied Context", mockContext, actualContext);
    }
}
