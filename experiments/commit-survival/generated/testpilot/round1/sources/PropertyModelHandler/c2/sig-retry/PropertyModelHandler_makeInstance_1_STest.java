package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyModelHandler_makeInstance_1_STest {

    /**
     * Helper that walks the class hierarchy looking for a field whose type is assignable
     * from the supplied {@code type}. This makes the test robust against field‑name changes
     * (e.g. {@code context} vs {@code ctx}) while still verifying that the correct objects
     * are stored inside the handler.
     */
    private static Field findFieldByType(Class<?> startClass, Class<?> type) throws NoSuchFieldException {
        Class<?> clazz = startClass;
        while (clazz != null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (type.isAssignableFrom(f.getType())) {
                    return f;
                }
            }
            clazz = clazz.getSuperclass();
        }
        throw new NoSuchFieldException("No field of type " + type.getName() + " found in class hierarchy of " + startClass.getName());
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockIc);

        // Assert: basic contract – non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be a PropertyModelHandler",
                handler instanceof PropertyModelHandler);

        // --------------------------------------------------------------------
        // Verify that the supplied Context is stored inside the handler.
        // --------------------------------------------------------------------
        Field contextField = findFieldByType(handler.getClass(), Context.class);
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler's Context should be the one supplied to makeInstance",
                mockContext, actualContext);

        // --------------------------------------------------------------------
        // Verify that the supplied ModelInterpretationContext is stored inside the handler.
        // --------------------------------------------------------------------
        Field icField = findFieldByType(handler.getClass(), ModelInterpretationContext.class);
        icField.setAccessible(true);
        Object actualIc = icField.get(handler);
        assertSame("Handler's ModelInterpretationContext should be the one supplied to makeInstance",
                mockIc, actualIc);
    }
}
