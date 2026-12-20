package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is a non‑null PropertyModelHandler
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of PropertyModelHandler",
                handler instanceof PropertyModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The 'context' field is declared in the superclass ModelHandlerBase,
        // so we need to locate it via reflection across the class hierarchy.
        Field ctxField = findField(handler.getClass(), "context");
        assertNotNull("Field 'context' should exist in the class hierarchy", ctxField);
        ctxField.setAccessible(true);
        Object actualContext = ctxField.get(handler);
        assertSame("Handler should retain the supplied Context", mockContext, actualContext);
    }

    /**
     * Walks up the class hierarchy to find a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findField(Class<?> clazz, String name) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // Continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
