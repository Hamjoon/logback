package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.mock;

/**
 * Tests the {@code addEventsDynamically} method of {@link EventPlayer}.
 *
 * The method is expected to insert the supplied {@code List<SaxEvent>} into the
 * internal {@code saxEvents} list at the position {@code currentIndex + offset}.
 *
 * This test sets up an {@code EventPlayer} with a known internal state using
 * reflection, invokes the method, and then verifies that the internal list
 * reflects the correct insertion point.
 */
public class EventPlayer_addEventsDynamically_3_SBTest {

    @Test
    public void testAddEventsDynamically() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare an EventPlayer with a known internal state.
        // --------------------------------------------------------------------
        // a) create a dummy interpreter (Mockito mock is sufficient)
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);

        // b) create the EventPlayer – it expects an interpreter and an initial list
        EventPlayer player = new EventPlayer(interpreter, new ArrayList<>());

        // Access the private fields via reflection.
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        Field currentIndexField = EventPlayer.class.getDeclaredField("currentIndex");
        currentIndexField.setAccessible(true);

        // Initialise the internal event list: [Start, Body, End]
        List<SaxEvent> initialEvents = new ArrayList<>();
        // the constructors of the concrete events require a lot of parameters;
        // we can safely pass nulls for everything we do not need for the test.
        Attributes emptyAttrs = new AttributesImpl();
        Locator nullLocator = null;
        initialEvents.add(new StartEvent(null, "root", null, null, emptyAttrs, nullLocator));
        initialEvents.add(new BodyEvent(null, "root", "initial body", nullLocator));
        initialEvents.add(new EndEvent(null, "root", null, null, nullLocator));
        saxEventsField.set(player, initialEvents);

        // Set currentIndex to 1 (i.e., after the first element).
        currentIndexField.setInt(player, 1);

        // --------------------------------------------------------------------
        // 2. Create a new list of events to be added dynamically.
        // --------------------------------------------------------------------
        List<SaxEvent> newEvents = Arrays.asList(
                new StartEvent(null, "inserted", null, null, emptyAttrs, nullLocator),
                new BodyEvent(null, "inserted", "dynamic body", nullLocator),
                new EndEvent(null, "inserted", null, null, nullLocator)
        );

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        // offset = 0 → insertion point = currentIndex + 0 = 1
        player.addEventsDynamically(newEvents, 0);

        // --------------------------------------------------------------------
        // 4. Verify the internal list now contains the events in the expected order.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<SaxEvent> resultingEvents = (List<SaxEvent>) saxEventsField.get(player);

        // Expected order:
        // 0: original StartEvent ("root")
        // 1-3: newly inserted events ("inserted")
        // 4: original BodyEvent ("root")
        // 5: original EndEvent ("root")
        assertThat(resultingEvents, hasSize(6));

        // Verify each element by its concrete class and name (where applicable).
        assertThat(resultingEvents.get(0), instanceOf(StartEvent.class));
        assertEquals("root", ((StartEvent) resultingEvents.get(0)).getName());

        assertThat(resultingEvents.get(1), instanceOf(StartEvent.class));
        assertEquals("inserted", ((StartEvent) resultingEvents.get(1)).getName());

        assertThat(resultingEvents.get(2), instanceOf(BodyEvent.class));
        assertEquals("inserted", ((BodyEvent) resultingEvents.get(2)).getElementName());

        assertThat(resultingEvents.get(3), instanceOf(EndEvent.class));
        assertEquals("inserted", ((EndEvent) resultingEvents.get(3)).getName());

        assertThat(resultingEvents.get(4), instanceOf(BodyEvent.class));
        assertEquals("root", ((BodyEvent) resultingEvents.get(4)).getElementName());

        assertThat(resultingEvents.get(5), instanceOf(EndEvent.class));
        assertEquals("root", ((EndEvent) resultingEvents.get(5)).getName());
    }
}
