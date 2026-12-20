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
     * Helper that walks the class hierarchy looking for a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object, made accessible
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // try the superclass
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

        // Verify that the handler stores the same Context instance that was supplied.
        // The 'context' field is defined somewhere in the inheritance chain of ModelHandlerBase,
        // so we locate it dynamically.
        Field contextField = findFieldInHierarchy(ModelHandlerBase.class, "context");
        Object storedContext = contextField.get(handler);
        assertSame("Handler should store the Context supplied to makeInstance",
                mockContext, storedContext);
    }
}
