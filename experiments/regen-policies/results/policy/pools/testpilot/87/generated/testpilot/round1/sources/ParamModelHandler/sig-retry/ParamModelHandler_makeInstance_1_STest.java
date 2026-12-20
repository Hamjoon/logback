package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link ParamModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class ParamModelHandler_makeInstance_1_STest {

    /**
     * Returns the first field of the given {@code type} that is declared in {@code clazz}
     * or any of its super‑classes. If no such field exists an {@link AssertionError}
     * is thrown.
     */
    private static Field findFieldByType(Class<?> clazz, Class<?> type) {
        Class<?> current = clazz;
        while (current != null) {
            for (Field f : current.getDeclaredFields()) {
                if (f.getType().equals(type)) {
                    f.setAccessible(true);
                    return f;
                }
            }
            current = current.getSuperclass();
        }
        fail("No field of type " + type.getName() + " found in class hierarchy of " + clazz.getName());
        return null; // unreachable
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockIC);

        // Assert: a non‑null handler of the correct concrete type is returned
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ParamModelHandler",
                handler instanceof ParamModelHandler);

        // Use reflection to verify that the internal fields have been set correctly.
        // The fields are declared somewhere in the class hierarchy (they may be
        // private in the superclass, so we locate them by type rather than by name).
        Field contextField = findFieldByType(handler.getClass(), Context.class);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should contain the supplied mock", mockContext, actualContext);

        Field icField = findFieldByType(handler.getClass(), ModelInterpretationContext.class);
        Object actualIC = icField.get(handler);
        assertSame("InterpretationContext field should contain the supplied mock",
                mockIC, actualIC);
    }
}
