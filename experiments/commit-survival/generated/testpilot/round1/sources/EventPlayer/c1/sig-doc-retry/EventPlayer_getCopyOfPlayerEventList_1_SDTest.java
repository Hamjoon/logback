package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link EventPlayer#getCopyOfPlayerEventList()}.
 */
public class EventPlayer_getCopyOfPlayerEventList_1_SDTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create a mock interpreter and the backing list
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        List<SaxEvent> backingList = new ArrayList<>();

        // Create the player with the mocked interpreter and the empty backing list
        EventPlayer player = new EventPlayer(interpreter, backingList);

        // Create three mock events and add them directly to the backing list
        SaxEvent ev1 = Mockito.mock(SaxEvent.class);
        SaxEvent ev2 = Mockito.mock(SaxEvent.class);
        SaxEvent ev3 = Mockito.mock(SaxEvent.class);

        backingList.add(ev1);
        backingList.add(ev2);
        backingList.add(ev3);

        // Act – obtain a copy of the internal list
        List<SaxEvent> copyBefore = player.getCopyOfPlayerEventList();

        // Assert – the copy contains exactly the three events in order
        assertEquals(3, copyBefore.size());
        assertThat(copyBefore, contains(ev1, ev2, ev3));

        // Act – modify the backing list after the copy was taken
        SaxEvent ev4 = Mockito.mock(SaxEvent.class);
        backingList.add(ev4);
        List<SaxEvent> copyAfter = player.getCopyOfPlayerEventList();

        // Assert – the original copy is unchanged (proves a defensive copy)
        assertEquals(3, copyBefore.size());
        assertThat(copyBefore, contains(ev1, ev2, ev3));

        // Assert – the new copy reflects the additional event
        assertEquals(4, copyAfter.size());
        assertThat(copyAfter, contains(ev1, ev2, ev3, ev4));
    }
}
