package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_makeInstance_1_STest {

    /**
     * Walks up the class hierarchy to find a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act – invoke the static factory method
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockIc);

        // Assert – a non‑null handler of the correct concrete type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertEquals("Handler should be an InsertFromJNDIModelHandler",
                InsertFromJNDIModelHandler.class, handler.getClass());

        // Verify that the handler kept a reference to the supplied Context
        Field contextField = findField(handler.getClass(), "context");
        Object storedContext = contextField.get(handler);
        assertSame("Handler must store the supplied Context", mockContext, storedContext);

        // Verify that the handler kept a reference to the supplied ModelInterpretationContext
        Field icField = findField(handler.getClass(), "ic");
        Object storedIc = icField.get(handler);
        assertSame("Handler must store the supplied ModelInterpretationContext", mockIc, storedIc);
    }
}
