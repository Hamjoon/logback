package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SDTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create a mock interpreter and a mutable backing list for the player
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        List<SaxEvent> backingList = new ArrayList<>();

        // The EventPlayer constructor expects the interpreter and the list that will hold events
        EventPlayer player = new EventPlayer(interpreter, backingList);

        // Create a few mock SaxEvent objects
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        SaxEvent e3 = Mockito.mock(SaxEvent.class);
        SaxEvent e4 = Mockito.mock(SaxEvent.class);

        // Act – add three events to the backing list (the way EventPlayer receives events)
        backingList.add(e1);
        backingList.add(e2);
        backingList.add(e3);

        // Obtain a copy of the internal list
        List<SaxEvent> copy1 = player.getCopyOfPlayerEventList();

        // Assert – the copy contains exactly the three events in insertion order
        assertThat(copy1, contains(e1, e2, e3));
        assertEquals(3, copy1.size());

        // The returned list must be a new instance each time
        List<SaxEvent> copyAgain = player.getCopyOfPlayerEventList();
        assertNotSame(copy1, copyAgain);

        // Modify the first copy and verify it does not affect the player’s internal state
        copy1.remove(0);
        assertEquals(2, copy1.size()); // local modification succeeded
        List<SaxEvent> afterLocalModification = player.getCopyOfPlayerEventList();
        assertEquals(3, afterLocalModification.size()); // player still sees three events

        // Add a fourth event to the backing list and verify a new copy reflects the change
        backingList.add(e4);
        List<SaxEvent> copy2 = player.getCopyOfPlayerEventList();
        assertThat(copy2, contains(e1, e2, e3, e4));
        assertEquals(4, copy2.size());

        // Ensure the earlier copy (copy1) is still unchanged (size 2 after we removed one element)
        assertEquals(2, copy1.size());
    }
}
