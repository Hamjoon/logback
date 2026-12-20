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
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

/**
 * Tests the {@code addEventsDynamically} method of {@link EventPlayer}.
 * The method should insert the supplied events at {@code currentIndex + offset}
 * inside the internal {@code saxEvents} list.
 */
public class EventPlayer_addEventsDynamically_3_SBTest {

    /** Helper to read a private String field from an event instance. */
    private static String getStringField(Object event, String fieldName) throws Exception {
        Field f = event.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (String) f.get(event);
    }

    @Test
    public void testAddEventsDynamically() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare an EventPlayer instance with a known internal state.
        // -----------------------------------------------------------------
        // The constructor of EventPlayer requires a SaxEventInterpreter and an
        // initial list of events.  For this test the interpreter is not used,
        // so we pass {@code null}.  The initial list will be replaced via
        // reflection anyway.
        EventPlayer player = new EventPlayer(null, new ArrayList<>());

        // Use reflection to set the private fields 'saxEvents' and 'currentIndex'.
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        List<SaxEvent> initialEvents = new ArrayList<>();

        // initial sequence: <root> ... </root>
        // The concrete constructors of the events in this Logback version require
        // several arguments (ElementPath, namespace, qName, Attributes, Locator).
        // We pass {@code null} for everything that is not relevant for the test.
        initialEvents.add(new StartEvent(null, "root", null, null, (Attributes) null, (Locator) null));
        initialEvents.add(new EndEvent(null, "root", null, null, (Locator) null));
        saxEventsField.set(player, initialEvents);

        Field currentIndexField = EventPlayer.class.getDeclaredField("currentIndex");
        currentIndexField.setAccessible(true);
        // Position the cursor after the first event (i.e., before the EndEvent)
        currentIndexField.setInt(player, 0);

        // -----------------------------------------------------------------
        // 2. Create a list of events that will be added dynamically.
        // -----------------------------------------------------------------
        List<SaxEvent> dynamicEvents = new ArrayList<>();
        dynamicEvents.add(new BodyEvent("dynamic-1", (Locator) null));
        dynamicEvents.add(new BodyEvent("dynamic-2", (Locator) null));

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
        assertEquals("root", getStringField(resultingEvents.get(0), "name"));

        assertThat(resultingEvents.get(1), Matchers.instanceOf(BodyEvent.class));
        assertEquals("dynamic-1", getStringField(resultingEvents.get(1), "body"));

        assertThat(resultingEvents.get(2), Matchers.instanceOf(BodyEvent.class));
        assertEquals("dynamic-2", getStringField(resultingEvents.get(2), "body"));

        assertThat(resultingEvents.get(3), Matchers.instanceOf(EndEvent.class));
        assertEquals("root", getStringField(resultingEvents.get(3), "name"));
    }
}
