package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertyModelHandler_makeInstance_1_STest {

    /**
     * Helper that tries to obtain a field with one of the given names from the supplied class
     * (including its super‑classes). Returns {@code null} if none of the names match.
     */
    private static Field findField(Class<?> clazz, String... possibleNames) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            for (String name : possibleNames) {
                try {
                    Field f = current.getDeclaredField(name);
                    f.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException ignored) {
                    // try next name
                }
            }
            current = current.getSuperclass();
        }
        // If we get here none of the names were found – throw the first exception for clarity
        throw new NoSuchFieldException(
                "None of the fields " + String.join(", ", possibleNames) + " found in class hierarchy of " + clazz);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        Object handlerObj = PropertyModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object must be a PropertyModelHandler
        assertNotNull("Handler should not be null", handlerObj);
        assertTrue("Handler should be an instance of PropertyModelHandler",
                handlerObj instanceof PropertyModelHandler);
        PropertyModelHandler handler = (PropertyModelHandler) handlerObj;

        // --------------------------------------------------------------------
        // Verify that the Context was stored correctly
        // --------------------------------------------------------------------
        Object storedContext;
        try {
            // Prefer a public getter if it exists
            Method getContext = handler.getClass().getMethod("getContext");
            storedContext = getContext.invoke(handler);
        } catch (NoSuchMethodException e) {
            // Fall back to reflection – the field name in the Logback source is "context"
            Field ctxField = findField(handler.getClass(), "context");
            storedContext = ctxField.get(handler);
        }
        assertSame("Context should be the same instance passed to makeInstance",
                mockContext, storedContext);

        // --------------------------------------------------------------------
        // Verify that the ModelInterpretationContext was stored correctly
        // --------------------------------------------------------------------
        Object storedIC;
        try {
            Method getIC = handler.getClass().getMethod("getInterpretationContext");
            storedIC = getIC.invoke(handler);
        } catch (NoSuchMethodException e) {
            // The field name has changed across Logback versions – try the known possibilities
            Field icField = findField(handler.getClass(),
                    "interpretationContext",   // older Logback versions
                    "modelInterpretationContext"); // newer Logback versions
            storedIC = icField.get(handler);
        }
        assertSame("InterpretationContext should be the same instance passed to makeInstance",
                mockIC, storedIC);

        // --------------------------------------------------------------------
        // Verify that a PropertyModelHandlerHelper was created and wired with the same IC
        // --------------------------------------------------------------------
        Field helperField = findField(handler.getClass(), "propertyModelHandlerHelper");
        Object helperObj = helperField.get(handler);
        assertNotNull("PropertyModelHandlerHelper should be instantiated", helperObj);
        assertTrue("Helper should be of type PropertyModelHandlerHelper",
                helperObj instanceof PropertyModelHandlerHelper);

        // The helper should retain the same ModelInterpretationContext
        Field helperICField = findField(helperObj.getClass(),
                "interpretationContext",          // typical name
                "modelInterpretationContext");    // fallback
        Object helperIC = helperICField.get(helperObj);
        assertSame("Helper's InterpretationContext should be the same as the one passed to makeInstance",
                mockIC, helperIC);
    }
}
