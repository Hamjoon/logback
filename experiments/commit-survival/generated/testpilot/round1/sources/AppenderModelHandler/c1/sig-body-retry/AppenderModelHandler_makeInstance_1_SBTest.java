package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of AppenderModelHandler",
                handler instanceof AppenderModelHandler);

        // Assert: the handler's internal context field should reference the supplied context
        try {
            // The 'context' field may be declared either in the concrete class or its superclass.
            Field contextField = findField(handler.getClass(), "context");
            assertNotNull("The 'context' field should exist in the handler hierarchy", contextField);
            contextField.setAccessible(true);
            Object actualContext = contextField.get(handler);
            assertSame("Handler's context should be the same as the supplied context",
                    mockContext, actualContext);
        } catch (IllegalAccessException e) {
            fail("Failed to access the context field via reflection: " + e.getMessage());
        }
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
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
            } catch (NoSuchFieldException ignored) {
                // Continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
