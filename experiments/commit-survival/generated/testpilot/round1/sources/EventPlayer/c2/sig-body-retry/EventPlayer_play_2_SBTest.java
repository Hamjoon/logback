package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.Interpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link EventPlayer#play()} method.
 */
public class EventPlayer_play_2_SBTest {

    @Test
    public void testPlay() {
        // Arrange – create a mock interpreter and a list of mixed SaxEvents
        Interpreter interpreter = Mockito.mock(Interpreter.class);

        List<SaxEvent> events = new ArrayList<>();
        // The constructors of the event classes require additional parameters (element path, attributes, locator, etc.).
        // For the purpose of this test we can safely pass null for those optional values.
        StartEvent startEvent = new StartEvent(null, "testElement", null, null);
        BodyEvent bodyEvent = new BodyEvent("some text", null);
        EndEvent endEvent = new EndEvent("testElement", null, null, null);

        events.add(startEvent);
        events.add(bodyEvent);
        events.add(endEvent);

        // EventPlayer expects (Interpreter, List<SaxEvent>) in its constructor
        EventPlayer player = new EventPlayer(interpreter, events);

        // Act – invoke the method under test
        player.play();

        // Assert – verify that the interpreter received the correct callbacks in order
        InOrder inOrder = Mockito.inOrder(interpreter);
        inOrder.verify(interpreter).startElement(startEvent);
        inOrder.verify(interpreter).characters(bodyEvent);
        inOrder.verify(interpreter).endElement(endEvent);
        Mockito.verifyNoMoreInteractions(interpreter);
    }
}
