package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the required mock Context.  The second argument
        // of makeInstance (the ModelInterpretationContext) is not part of
        // the public API of the version of Logback used in the kata, so we
        // obtain the method reflectively and pass a null value.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // Act – locate the static factory method and invoke it reflectively.
        // -----------------------------------------------------------------
        Method makeInstance = null;
        for (Method m : EventEvaluatorModelHandler.class.getDeclaredMethods()) {
            if (m.getName().equals("makeInstance") && m.getParameterCount() == 2) {
                makeInstance = m;
                break;
            }
        }
        assertNotNull("EventEvaluatorModelHandler must have a makeInstance(Context, ? ) method", makeInstance);
        makeInstance.setAccessible(true);
        Object handler = makeInstance.invoke(null, mockContext, null);
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of EventEvaluatorModelHandler",
                handler instanceof EventEvaluatorModelHandler);

        // -----------------------------------------------------------------
        // Verify that the handler retained the supplied Context.
        // The field is named 'context' in ModelHandlerBase.
        // -----------------------------------------------------------------
        Field contextField = handler.getClass().getSuperclass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler must retain the supplied Context", mockContext, storedContext);

        // -----------------------------------------------------------------
        // Verify that a DefaultNestedComponentRegistry has been created.
        // The field is named 'nestedComponentRegistry' in ModelHandlerBase.
        // -----------------------------------------------------------------
        Field registryField = handler.getClass().getSuperclass().getDeclaredField("nestedComponentRegistry");
        registryField.setAccessible(true);
        Object registry = registryField.get(handler);
        assertNotNull("NestedComponentRegistry must be initialised", registry);
        assertTrue("NestedComponentRegistry should be a DefaultNestedComponentRegistry",
                registry instanceof DefaultNestedComponentRegistry);

        // -----------------------------------------------------------------
        // Verify that the registry knows about EventEvaluatorModel.
        // The map is a private field called 'nestedComponentModelClassMap'.
        // -----------------------------------------------------------------
        Field mapField = DefaultNestedComponentRegistry.class
                .getDeclaredField("nestedComponentModelClassMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> map = (Map<Class<?>, Class<?>>) mapField.get(registry);
        assertTrue("Registry must contain a mapping for EventEvaluatorModel",
                map.containsKey(EventEvaluatorModel.class));
    }
}
