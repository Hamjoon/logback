package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ElseModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ElseModelHandler",
                handler instanceof ElseModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The 'context' field is defined in ModelHandlerBase (or one of its super‑classes);
        // we locate it reflectively by walking the class hierarchy.
        try {
            Field ctxField = findFieldInHierarchy(ModelHandlerBase.class, "context");
            assertNotNull("Field 'context' should exist in the class hierarchy", ctxField);
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("Handler should retain the supplied Context instance", mockContext, actualContext);
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'context' field on ModelHandlerBase: " + e.getMessage());
        }
    }

    /**
     * Walks up the class hierarchy starting at {@code startClass} looking for a declared
     * field with the given {@code name}. Returns the {@link Field} if found, otherwise {@code null}.
     */
    private static Field findFieldInHierarchy(Class<?> startClass, String name) {
        Class<?> cls = startClass;
        while (cls != null) {
            try {
                return cls.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // try the superclass
                cls = cls.getSuperclass();
            }
        }
        return null;
    }
}
