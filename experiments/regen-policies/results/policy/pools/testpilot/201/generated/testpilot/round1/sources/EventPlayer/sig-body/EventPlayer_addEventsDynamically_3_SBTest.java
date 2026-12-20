package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests the {@code addEventsDynamically} method of {@link EventPlayer}.
 * The method should insert the supplied events at {@code currentIndex + offset}
 * inside the internal {@code saxEvents} list.
 */
public class EventPlayer_addEventsDynamically_3_SBTest {

    @Test
    public void testAddEventsDynamically() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare an EventPlayer instance with a known internal state.
        // -----------------------------------------------------------------
        EventPlayer player = new EventPlayer();

        // Use reflection to set the private fields 'saxEvents' and 'currentIndex'.
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        List<SaxEvent> initialEvents = new ArrayList<>();
        // initial sequence: <root> ... </root>
        initialEvents.add(new StartEvent("root"));
        initialEvents.add(new EndEvent("root"));
        saxEventsField.set(player, initialEvents);

        Field currentIndexField = EventPlayer.class.getDeclaredField("currentIndex");
        currentIndexField.setAccessible(true);
        // Position the cursor after the first event (i.e., before the EndEvent)
        currentIndexField.setInt(player, 0);

        // -----------------------------------------------------------------
        // 2. Create a list of events that will be added dynamically.
        // -----------------------------------------------------------------
        List<SaxEvent> dynamicEvents = new ArrayList<>();
        dynamicEvents.add(new BodyEvent("dynamic-1"));
        dynamicEvents.add(new BodyEvent("dynamic-2"));

        // -----------------------------------------------------------------
        // 3. Invoke the method under test with offset = 1.
        //    Expected insertion index = currentIndex (0) + offset (1) = 1.
        // -----------------------------------------------------------------
        player.addEventsDynamically(dynamicEvents, 1);

        // -----------------------------------------------------------------
        // 4. Retrieve the internal list again and verify the ordering.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<SaxEvent> resultingEvents = (List<SaxEvent>) saxEventsField.get(player);

        // Expected order:
        // 0: StartEvent("root")
        // 1: BodyEvent("dynamic-1")
        // 2: BodyEvent("dynamic-2")
        // 3: EndEvent("root")
        assertEquals("Resulting list size should be 4", 4, resultingEvents.size());

        assertThat(resultingEvents.get(0), Matchers.instanceOf(StartEvent.class));
        assertEquals("root", ((StartEvent) resultingEvents.get(0)).getName());

        assertThat(resultingEvents.get(1), Matchers.instanceOf(BodyEvent.class));
        assertEquals("dynamic-1", ((BodyEvent) resultingEvents.get(1)).getBody());

        assertThat(resultingEvents.get(2), Matchers.instanceOf(BodyEvent.class));
        assertEquals("dynamic-2", ((BodyEvent) resultingEvents.get(2)).getBody());

        assertThat(resultingEvents.get(3), Matchers.instanceOf(EndEvent.class));
        assertEquals("root", ((EndEvent) resultingEvents.get(3)).getName());
    }
}
