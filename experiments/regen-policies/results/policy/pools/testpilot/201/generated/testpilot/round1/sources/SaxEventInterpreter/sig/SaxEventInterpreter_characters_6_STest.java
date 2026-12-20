package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_characters_6_STest {

    @Test
    public void testCharacters() throws Exception {
        // Arrange – create interpreter with a dummy context
        SaxEventInterpreter interpreter = new SaxEventInterpreter(new Context());

        // Obtain the private ActionStack field and push a mock Action onto it
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        ActionStack actionStack = (ActionStack) stackField.get(interpreter);

        Action mockAction = Mockito.mock(Action.class);
        actionStack.push(mockAction);

        // Create a BodyEvent containing some characters
        String text = "sample text";
        char[] chars = text.toCharArray();
        BodyEvent bodyEvent = new BodyEvent(chars, 0, chars.length);

        // Act – invoke the method under test
        interpreter.characters(bodyEvent);

        // Assert – the mock Action's body method should have been called exactly once with the same event
        Mockito.verify(mockAction, Mockito.times(1)).body(bodyEvent);

        // Also verify that the event was added to the interpreter's internal event list
        Field listField = SaxEventInterpreter.class.getDeclaredField("eventList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) listField.get(interpreter);
        assertEquals("Event list should contain exactly one element", 1, eventList.size());
        assertSame("The stored event should be the same BodyEvent instance", bodyEvent, eventList.get(0));
    }
}
