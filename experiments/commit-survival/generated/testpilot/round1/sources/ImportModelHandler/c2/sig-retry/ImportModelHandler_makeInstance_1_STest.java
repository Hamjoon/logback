package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImportModelHandler_makeInstance_1_STest {

    /**
     * Retrieves a {@link Field} with the given name from the supplied class or any of its super‑classes.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} (already made accessible)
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
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ImportModelHandler",
                handler instanceof ImportModelHandler);

        // Use reflection to verify that the internal fields were correctly set.
        // The fields are declared somewhere in the class hierarchy (ModelHandlerBase or its super‑classes).
        Field contextField = findFieldInHierarchy(handler.getClass(), "context");
        Object actualContext = contextField.get(handler);
        assertSame("Context field should contain the supplied Context instance",
                mockContext, actualContext);

        Field icField = findFieldInHierarchy(handler.getClass(), "interpretationContext");
        Object actualIc = icField.get(handler);
        assertSame("InterpretationContext field should contain the supplied ModelInterpretationContext instance",
                mockIc, actualIc);
    }
}
