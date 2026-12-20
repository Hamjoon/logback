package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_addEventsDynamically_3_SBTest {

    @Test
    public void testAddEventsDynamically() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare an EventPlayer instance with a known internal state.
        // -----------------------------------------------------------------
        // EventPlayer does not have a no‑arg constructor.  It requires a
        // SaxEventInterpreter and an initial list of events.  We can pass a
        // mock interpreter and an empty list – the real list will be injected
        // later via reflection.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        List<SaxEvent> placeholderList = new ArrayList<>();
        EventPlayer player = new EventPlayer(interpreter, placeholderList);

        // The EventPlayer class keeps its events in a private List<SaxEvent>
        // called "saxEvents".  We initialise it via reflection.
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        List<SaxEvent> initialEvents = new ArrayList<>();

        // Create three distinct mock events to act as the original list.
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        SaxEvent e3 = Mockito.mock(SaxEvent.class);
        initialEvents.add(e1);
        initialEvents.add(e2);
        initialEvents.add(e3);

        // Inject the list into the player.
        saxEventsField.set(player, initialEvents);

        // The method also uses a private int field called "currentIndex".
        // For this test we want it to be 0 so that the offset is applied
        // directly to the start of the list.
        Field currentIndexField = EventPlayer.class.getDeclaredField("currentIndex");
        currentIndexField.setAccessible(true);
        currentIndexField.setInt(player, 0);

        // -----------------------------------------------------------------
        // 2. Prepare the events that will be added dynamically.
        // -----------------------------------------------------------------
        List<SaxEvent> newEvents = new ArrayList<>();
        SaxEvent n1 = Mockito.mock(SaxEvent.class);
        SaxEvent n2 = Mockito.mock(SaxEvent.class);
        newEvents.add(n1);
        newEvents.add(n2);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        // offset = 1 → insertion point = currentIndex (0) + 1 = 1
        player.addEventsDynamically(newEvents, 1);

        // -----------------------------------------------------------------
        // 4. Verify the internal list now reflects the expected order.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<SaxEvent> resultingList = (List<SaxEvent>) saxEventsField.get(player);

        // Expected order: e1, n1, n2, e2, e3
        assertEquals("Resulting list size is wrong", 5, resultingList.size());
        assertSame("Element 0 should be the original first event", e1, resultingList.get(0));
        assertSame("Element 1 should be the first newly added event", n1, resultingList.get(1));
        assertSame("Element 2 should be the second newly added event", n2, resultingList.get(2));
        assertSame("Element 3 should be the original second event", e2, resultingList.get(3));
        assertSame("Element 4 should be the original third event", e3, resultingList.get(4));
    }
}
