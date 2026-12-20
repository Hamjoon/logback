package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertyModelHandler_makeInstance_1_STest {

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

        // Verify that the Context was stored correctly
        // Prefer a public getter if it exists; otherwise fall back to reflection on the field.
        Object storedContext = null;
        try {
            Method getContext = handler.getClass().getMethod("getContext");
            storedContext = getContext.invoke(handler);
        } catch (NoSuchMethodException ignored) {
            Field ctxField = handler.getClass().getSuperclass().getDeclaredField("context");
            ctxField.setAccessible(true);
            storedContext = ctxField.get(handler);
        }
        assertSame("Context should be the same instance passed to makeInstance", mockContext, storedContext);

        // Verify that the ModelInterpretationContext was stored correctly
        Object storedIC = null;
        try {
            Method getIC = handler.getClass().getMethod("getInterpretationContext");
            storedIC = getIC.invoke(handler);
        } catch (NoSuchMethodException ignored) {
            Field icField = handler.getClass().getSuperclass().getDeclaredField("interpretationContext");
            icField.setAccessible(true);
            storedIC = icField.get(handler);
        }
        assertSame("InterpretationContext should be the same instance passed to makeInstance",
                mockIC, storedIC);

        // Verify that a PropertyModelHandlerHelper was created and wired with the same IC
        Field helperField = handler.getClass().getDeclaredField("propertyModelHandlerHelper");
        helperField.setAccessible(true);
        Object helperObj = helperField.get(handler);
        assertNotNull("PropertyModelHandlerHelper should be instantiated", helperObj);
        assertTrue("Helper should be of type PropertyModelHandlerHelper",
                helperObj instanceof PropertyModelHandlerHelper);

        // The helper should retain the same ModelInterpretationContext
        Field helperICField = helperObj.getClass().getDeclaredField("interpretationContext");
        helperICField.setAccessible(true);
        Object helperIC = helperICField.get(helperObj);
        assertSame("Helper's InterpretationContext should be the same as the one passed to makeInstance",
                mockIC, helperIC);
    }
}
