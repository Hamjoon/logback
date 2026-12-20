package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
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

        // The ModelInterpretationContext class may not be on the compile‑time classpath,
        // therefore we load it reflectively and create a mock of it.
        Class<?> micClass = Class.forName("ch.qos.logback.core.model.ModelInterpretationContext");
        Object mockMic = Mockito.mock(micClass);

        // Act: invoke the static factory method via reflection
        Method makeInstance = PropertyModelHandler.class.getDeclaredMethod("makeInstance", Context.class, micClass);
        Object handlerBase = makeInstance.invoke(null, mockContext, mockMic);

        // Assert: the returned object must be a PropertyModelHandler
        assertNotNull("Handler should not be null", handlerBase);
        assertTrue("Handler should be an instance of PropertyModelHandler",
                handlerBase instanceof PropertyModelHandler);
        PropertyModelHandler handler = (PropertyModelHandler) handlerBase;

        // Verify that the internal Context field was set correctly
        Field contextField = PropertyModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object contextValue = contextField.get(handler);
        assertSame("Context field should contain the mock context", mockContext, contextValue);

        // Verify that the internal ModelInterpretationContext field was set correctly
        Field micField = PropertyModelHandler.class.getDeclaredField("ic");
        micField.setAccessible(true);
        Object micValue = micField.get(handler);
        assertSame("ModelInterpretationContext field should contain the mock MIC", mockMic, micValue);

        // Verify that a PropertyModelHandlerHelper was created and wired
        Field helperField = PropertyModelHandler.class.getDeclaredField("helper");
        helperField.setAccessible(true);
        Object helperObj = helperField.get(handler);
        assertNotNull("Helper should have been instantiated", helperObj);
        assertTrue("Helper should be of type PropertyModelHandlerHelper",
                helperObj instanceof PropertyModelHandlerHelper);
        PropertyModelHandlerHelper helper = (PropertyModelHandlerHelper) helperObj;

        // The helper should retain the same Context and ModelInterpretationContext
        Field helperContextField = PropertyModelHandlerHelper.class.getDeclaredField("context");
        helperContextField.setAccessible(true);
        Object helperContext = helperContextField.get(helper);
        assertSame("Helper's context should be the same as the handler's context",
                mockContext, helperContext);

        Field helperMicField = PropertyModelHandlerHelper.class.getDeclaredField("ic");
        helperMicField.setAccessible(true);
        Object helperMic = helperMicField.get(helper);
        assertSame("Helper's ModelInterpretationContext should be the same as the handler's MIC",
                mockMic, helperMic);

        // Verify that the helper's scope is the default (LOCAL)
        Field scopeField = PropertyModelHandlerHelper.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Object scopeValue = scopeField.get(helper);
        assertEquals("Helper's scope should be ActionUtil.Scope.LOCAL by default",
                ActionUtil.Scope.LOCAL, scopeValue);
    }
}
