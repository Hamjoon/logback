package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_STest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create mocks for the interpreter and three distinct SaxEvent instances
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        SaxEvent e3 = Mockito.mock(SaxEvent.class);

        // Build the internal event list that the EventPlayer will wrap
        List<SaxEvent> internalList = new ArrayList<>();
        internalList.add(e1);
        internalList.add(e2);
        internalList.add(e3);

        // Create the EventPlayer with the mocked interpreter and the prepared list
        EventPlayer player = new EventPlayer(interpreter, internalList);

        // Act – obtain a copy of the internal list
        List<SaxEvent> copy1 = player.getCopyOfPlayerEventList();

        // Assert – the copy contains the three events in the order they were added
        assertNotNull("Copy of event list should not be null", copy1);
        assertEquals("Copy should contain three elements", 3, copy1.size());
        assertSame("First element should be e1", e1, copy1.get(0));
        assertSame("Second element should be e2", e2, copy1.get(1));
        assertSame("Third element should be e3", e3, copy1.get(2));

        // The returned list must be a new instance (i.e., not the internal list itself)
        List<SaxEvent> copy2 = player.getCopyOfPlayerEventList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Modifying the returned list must not affect the player's internal list
        copy1.remove(0);
        List<SaxEvent> copyAfterModification = player.getCopyOfPlayerEventList();
        assertEquals("Internal list should remain unchanged after external modification",
                3, copyAfterModification.size());
        assertSame("First element should still be e1 after external modification",
                e1, copyAfterModification.get(0));
    }
}
