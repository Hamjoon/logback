package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_characters_6_STest {

    @Test
    public void testCharacters() throws Exception {
        // Arrange – create interpreter with a concrete Context implementation
        SaxEventInterpreter interpreter = new SaxEventInterpreter(new ContextBase());

        // Obtain the private ActionStack field and push a mock Action onto it via reflection
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        Object actionStack = stackField.get(interpreter);
        Method pushMethod = actionStack.getClass().getDeclaredMethod("push", Action.class);
        pushMethod.setAccessible(true);
        Action mockAction = Mockito.mock(Action.class);
        pushMethod.invoke(actionStack, mockAction);

        // Create a BodyEvent containing some characters (the real constructor expects a String and a Locator)
        String text = "sample text";
        Locator locator = Mockito.mock(Locator.class);
        BodyEvent bodyEvent = new BodyEvent(text, locator);

        // Act – invoke the method under test
        interpreter.characters(bodyEvent);

        // Assert – the mock Action's body method should have been called exactly once with the same text
        ArgumentCaptor<SaxEventInterpretationContext> ctxCaptor = ArgumentCaptor.forClass(SaxEventInterpretationContext.class);
        ArgumentCaptor<String> textCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockAction, Mockito.times(1)).body(ctxCaptor.capture(), textCaptor.capture());
        assertEquals("The body text passed to the Action should match", text, textCaptor.getValue());

        // Also verify that the event was added to the interpreter's internal event list
        Field listField = SaxEventInterpreter.class.getDeclaredField("eventList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> eventList = (List<Object>) listField.get(interpreter);
        assertEquals("Event list should contain exactly one element", 1, eventList.size());
        assertSame("The stored event should be the same BodyEvent instance", bodyEvent, eventList.get(0));
    }
}
