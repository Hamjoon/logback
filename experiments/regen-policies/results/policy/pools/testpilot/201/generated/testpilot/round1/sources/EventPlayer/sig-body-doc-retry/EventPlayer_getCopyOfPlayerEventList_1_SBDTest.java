package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SBDTest {

    @Test
    public void testGetCopyOfPlayerEventList() throws Exception {
        // Mock the interpreter required by the EventPlayer constructor
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        // Provide an empty list that will be populated via reflection
        List<SaxEvent> initialList = new ArrayList<>();

        // Create the EventPlayer instance using the mocked interpreter and the empty list
        EventPlayer player = new EventPlayer(interpreter, initialList);

        // Create three mock SaxEvent objects
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        SaxEvent e3 = Mockito.mock(SaxEvent.class);

        // Use reflection to reach the private 'saxEvents' list and populate it
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> internalList = (List<SaxEvent>) saxEventsField.get(player);
        internalList.add(e1);
        internalList.add(e2);
        internalList.add(e3);

        // Obtain a copy via the method under test
        List<SaxEvent> copy1 = player.getCopyOfPlayerEventList();

        // Verify that the copy is a different object
        assertNotSame("Returned list should be a new instance", internalList, copy1);

        // Verify size and order
        assertEquals("Copy should contain the same number of events", 3, copy1.size());
        assertEquals("First element should match", e1, copy1.get(0));
        assertEquals("Second element should match", e2, copy1.get(1));
        assertEquals("Third element should match", e3, copy1.get(2));

        // Mutate the returned copy and ensure the internal list is unaffected
        copy1.remove(0);
        assertEquals("Internal list should remain unchanged after mutating the copy", 3, internalList.size());

        // Obtain a second copy and ensure it reflects the original internal state
        List<SaxEvent> copy2 = player.getCopyOfPlayerEventList();
        assertEquals("Second copy should still contain all three events", 3, copy2.size());
        assertEquals("Second copy should be a new instance", copy1.getClass(), copy2.getClass());
        assertNotSame("Each call should return a distinct list instance", copy1, copy2);
    }
}
