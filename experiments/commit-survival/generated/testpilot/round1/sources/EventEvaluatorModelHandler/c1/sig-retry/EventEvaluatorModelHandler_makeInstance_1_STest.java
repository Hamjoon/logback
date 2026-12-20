package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a mock Context (the only required argument)
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // ------------------------------------------------------------
        // Act – invoke the static factory method via reflection.
        // The signature of makeInstance may differ between Logback
        // versions (one‑arg or two‑arg).  Using reflection makes the test
        // robust against those differences.
        // ------------------------------------------------------------
        Method makeInstanceMethod = null;
        for (Method m : EventEvaluatorModelHandler.class.getDeclaredMethods()) {
            if (m.getName().equals("makeInstance")) {
                makeInstanceMethod = m;
                break;
            }
        }
        assertNotNull("EventEvaluatorModelHandler must have a static makeInstance method", makeInstanceMethod);
        makeInstanceMethod.setAccessible(true);

        Object handler;
        if (makeInstanceMethod.getParameterCount() == 2) {
            // The second argument (ModelInterpretationContext) is not needed for the
            // assertions performed here, so we pass null.
            handler = makeInstanceMethod.invoke(null, mockContext, null);
        } else {
            handler = makeInstanceMethod.invoke(null, mockContext);
        }

        // ------------------------------------------------------------
        // Assert – basic contract of the factory method
        // ------------------------------------------------------------
        assertNotNull("Handler must not be null", handler);
        assertTrue("Handler should be an instance of EventEvaluatorModelHandler",
                handler instanceof EventEvaluatorModelHandler);

        // ------------------------------------------------------------
        // Verify that the handler knows the correct model and component classes.
        // These values are stored in private fields (modelClass, componentClass)
        // in the current Logback implementation, so we access them via reflection.
        // ------------------------------------------------------------
        Field modelClassField = handler.getClass().getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        Object modelClass = modelClassField.get(handler);
        assertEquals("Model class must be EventEvaluatorModel",
                EventEvaluatorModel.class, modelClass);

        Field componentClassField = handler.getClass().getDeclaredField("componentClass");
        componentClassField.setAccessible(true);
        Object componentClass = componentClassField.get(handler);
        assertEquals("Component class must be EventEvaluator",
                EventEvaluator.class, componentClass);

        // ------------------------------------------------------------
        // Verify that the handler has a non‑null Action of the expected inner type.
        // ------------------------------------------------------------
        Field actionField = handler.getClass().getDeclaredField("action");
        actionField.setAccessible(true);
        Object action = actionField.get(handler);
        assertNotNull("Action must not be null", action);
        assertEquals("Action must be EventEvaluatorModelHandler.EventEvaluatorAction",
                EventEvaluatorModelHandler.EventEvaluatorAction.class, action.getClass());

        // ------------------------------------------------------------
        // Verify that the context stored in the handler is the one we supplied.
        // ------------------------------------------------------------
        Field contextField = handler.getClass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertEquals("Handler context must be the supplied context",
                mockContext, storedContext);
    }
}
