package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EventPlayer#addEventsDynamically(List, int)}.
 */
public class EventPlayer_addEventsDynamically_3_STest {

    @Test
    public void testAddEventsDynamically() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build the original event list and create the EventPlayer.
        // -----------------------------------------------------------------
        List<SaxEvent> original = new ArrayList<>();

        // constructors require a number of arguments – we can safely pass nulls
        // because the test does not depend on their values.
        StartEvent start1 = new StartEvent(null, null, null, null, null, null);
        BodyEvent body1 = new BodyEvent(null, null);
        EndEvent end1 = new EndEvent(null, null, null, null);

        original.add(start1);
        original.add(body1);
        original.add(end1);

        // a no‑op interpreter – EventPlayer only needs an instance.
        SaxEventInterpreter dummyInterpreter = new SaxEventInterpreter() {
            @Override
            public void interpret(SaxEvent event) {
                // no operation
            }
        };

        EventPlayer player = new EventPlayer(dummyInterpreter, original);

        // -----------------------------------------------------------------
        // 2. Advance the cursor once so that the insertion point is after the
        //    first event (cursor == 1).
        // -----------------------------------------------------------------
        assertSame("first event returned by next()", start1, player.next());

        // -----------------------------------------------------------------
        // 3. Prepare a list of events to be added dynamically.
        // -----------------------------------------------------------------
        List<SaxEvent> toAdd = new ArrayList<>();
        StartEvent start2 = new StartEvent(null, null, null, null, null, null);
        EndEvent end2 = new EndEvent(null, null, null, null);
        toAdd.add(start2);
        toAdd.add(end2);

        // -----------------------------------------------------------------
        // 4. Insert the new events at the current cursor position (offset = 0).
        // -----------------------------------------------------------------
        player.addEventsDynamically(toAdd, 0);

        // -----------------------------------------------------------------
        // 5. Verify the internal event list reflects the insertion order.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<SaxEvent> internal = (List<SaxEvent>) getPrivateField(player, "eventList");

        List<SaxEvent> expectedOrder = Arrays.asList(start1, start2, body1, end2, end1);
        assertEquals("event list size after insertion", expectedOrder.size(), internal.size());
        assertThat("event list order after insertion", internal, Matchers.contains(expectedOrder.toArray()));

        // -----------------------------------------------------------------
        // 6. Verify that subsequent calls to next() return events in the new order.
        // -----------------------------------------------------------------
        assertSame("second event after insertion", start2, player.next());
        assertSame("third event after insertion", body1, player.next());
        assertSame("fourth event after insertion", end2, player.next());
        assertSame("fifth event after insertion", end1, player.next());

        // No more events should be left.
        assertNull("no further events", player.next());
    }

    /**
     * Utility method to fetch a private field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the private field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
