package ch.qos.logback.core.joran.spi;

// Use the same imports that the test needs.
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

// Added missing import for the Interpreter interface.
import ch.qos.logback.core.joran.spi.Interpreter;

/**
 * Tests the {@link EventPlayer#play()} method.
 *
 * The test creates a list containing one {@link StartEvent},
 * one {@link BodyEvent} and one {@link EndEvent}.  A Mockito mock
 * {@link Interpreter} is supplied to the {@link EventPlayer}.  After
 * invoking {@code play()} we verify that the interpreter receives the
 * events in the correct order and with the exact same objects that
 * were placed in the list.
 */
public class EventPlayer_play_2_SBTest {

    @Test
    public void testPlay() {
        // -----------------------------------------------------------------
        // 1. Prepare a list of SaxEvent objects (mocked, only the type matters)
        // -----------------------------------------------------------------
        StartEvent startEvent = mock(StartEvent.class);
        BodyEvent bodyEvent = mock(BodyEvent.class);
        EndEvent endEvent = mock(EndEvent.class);

        List<SaxEvent> events = new ArrayList<>();
        events.add(startEvent);
        events.add(bodyEvent);
        events.add(endEvent);

        // -----------------------------------------------------------------
        // 2. Mock the Interpreter that the EventPlayer will delegate to
        // -----------------------------------------------------------------
        Interpreter interpreter = mock(Interpreter.class);

        // -----------------------------------------------------------------
        // 3. Create the EventPlayer with the mocked interpreter and the list
        // -----------------------------------------------------------------
        EventPlayer player = new EventPlayer(events, interpreter);

        // -----------------------------------------------------------------
        // 4. Execute the method under test
        // -----------------------------------------------------------------
        player.play();

        // -----------------------------------------------------------------
        // 5. Verify that the interpreter was called with the right events
        //    and in the correct order.
        // -----------------------------------------------------------------
        InOrder inOrder = inOrder(interpreter);
        inOrder.verify(interpreter).startElement(startEvent);
        inOrder.verify(interpreter).characters(bodyEvent);
        inOrder.verify(interpreter).endElement(endEvent);
        inOrder.verifyNoMoreInteractions();

        // -----------------------------------------------------------------
        // 6. (Optional) Verify that the internal index ends up at the list size.
        //    This uses reflection because the field is package‑private.
        // -----------------------------------------------------------------
        try {
            java.lang.reflect.Field indexField = EventPlayer.class.getDeclaredField("currentIndex");
            indexField.setAccessible(true);
            int currentIndex = (int) indexField.get(player);
            assertEquals(events.size(), currentIndex);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access EventPlayer.currentIndex: " + e.getMessage());
        }
    }
}
