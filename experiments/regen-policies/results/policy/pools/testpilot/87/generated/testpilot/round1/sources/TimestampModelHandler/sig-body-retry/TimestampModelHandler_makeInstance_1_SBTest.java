package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimestampModelHandler_makeInstance_1_SBTest {

    /**
     * Helper that walks the class hierarchy looking for a declared field with the given name.
     * This makes the test robust against the field being declared in a superclass of
     * {@link ModelHandlerBase} (or even in {@link TimestampModelHandler} itself).
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is non‑null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be a TimestampModelHandler",
                handler instanceof TimestampModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The Context field is defined somewhere in the handler hierarchy; we locate it via reflection.
        try {
            Field ctxField = findFieldInHierarchy(handler.getClass(), "context");
            Object actualContext = ctxField.get(handler);
            assertSame("Handler should retain the supplied Context instance", mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on the 'context' field failed: " + e);
        }
    }
}
