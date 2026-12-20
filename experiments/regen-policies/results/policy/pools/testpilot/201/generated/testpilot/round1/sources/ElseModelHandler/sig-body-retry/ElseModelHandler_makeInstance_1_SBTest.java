package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ElseModelHandler_makeInstance_1_SBTest {

    /**
     * Retrieves a declared field with the given name from the supplied class or any of its super‑classes.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object (made accessible)
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field getFieldFromHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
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
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ElseModelHandler",
                handler instanceof ElseModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The 'context' field is defined in ModelHandlerBase (or one of its super‑classes);
        // we locate it via reflection that walks the class hierarchy.
        Field contextField = getFieldFromHierarchy(handler.getClass(), "context");
        Object storedContext = contextField.get(handler);
        assertSame("Handler should store the Context supplied to makeInstance",
                mockContext, storedContext);
    }
}
