package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThenModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);

        // Additionally verify that the handler holds the same Context instance that was supplied.
        // The 'context' field is defined in a superclass (ContextAwareBase), so we need to walk
        // up the class hierarchy to locate it.
        Field ctxField = findFieldInHierarchy(handler.getClass(), "context");
        assertNotNull("Could not locate a field named 'context' in the class hierarchy", ctxField);
        ctxField.setAccessible(true);
        try {
            Object actualContext = ctxField.get(handler);
            assertSame("Handler's context should be the same instance passed to makeInstance",
                    mockContext, actualContext);
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'context' field via reflection: " + e);
        }
    }

    /**
     * Walks up the class hierarchy to find a declared field with the given name.
     *
     * @param startClass the class to start the search from
     * @param fieldName  the name of the field to locate
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findFieldInHierarchy(Class<?> startClass, String fieldName) {
        Class<?> cls = startClass;
        while (cls != null) {
            try {
                return cls.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                // Continue searching in the superclass
                cls = cls.getSuperclass();
            }
        }
        return null;
    }
}
