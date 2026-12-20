package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventPlayer_getCopyOfPlayerEventList_1_STest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create an EventPlayer and populate it with a few events
        EventPlayer player = new EventPlayer();

        StartEvent start = new StartEvent("root", null);
        BodyEvent body = new BodyEvent("some text");
        EndEvent end = new EndEvent("root");

        player.addEvent(start);
        player.addEvent(body);
        player.addEvent(end);

        // Act – obtain a copy of the internal event list
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // Assert – the copy contains exactly the events we added, in order
        assertThat(copy, contains(start, body, end));

        // Assert – the copy is a separate list (modifying the player later does not affect the copy)
        StartEvent extra = new StartEvent("extra", null);
        player.addEvent(extra); // mutate the original player after the copy was taken

        // The copy should still have size 3, not 4
        assertEquals(3, copy.size());
        // The original player now has 4 events; verify this to be sure the mutation happened
        assertEquals(4, player.getCopyOfPlayerEventList().size());

        // Additionally, ensure the copy is not the same object as the list returned on a second call
        List<SaxEvent> secondCopy = player.getCopyOfPlayerEventList();
        assertNotSame(secondCopy, copy);
    }
}
