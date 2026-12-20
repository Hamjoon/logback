package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SaxEventInterpreter_characters_6_STest {

    @Test
    public void testCharacters() throws Exception {
        // Create the interpreter instance
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // (Optional) give it a dummy context to avoid NPEs inside actions
        Context dummyContext = Mockito.mock(Context.class);
        // SaxEventInterpreter has a protected field 'contextAware' that holds the context.
        // We set it via reflection.
        Field ctxAwareField = SaxEventInterpreter.class.getDeclaredField("contextAware");
        ctxAwareField.setAccessible(true);
        ContextAwareImpl ctxAware = (ContextAwareImpl) ctxAwareField.get(interpreter);
        ctxAware.setContext(dummyContext);

        // Create a mock Action and push it onto the interpreter's ActionStack
        Action mockAction = Mockito.mock(Action.class);

        // Access the private ActionStack field
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        Object stackObj = stackField.get(interpreter); // this is an instance of ActionStack

        // Invoke pushObject on the ActionStack
        Method pushMethod = stackObj.getClass().getMethod("pushObject", Object.class);
        pushMethod.invoke(stackObj, mockAction);

        // Create a mock BodyEvent
        BodyEvent bodyEvent = Mockito.mock(BodyEvent.class);

        // Call the method under test
        interpreter.characters(bodyEvent);

        // Verify that the mock action received the body event exactly once
        Mockito.verify(mockAction, Mockito.times(1)).body(bodyEvent);
    }
}
