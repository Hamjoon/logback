package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_addEventsDynamically_3_STest {

    /**
     * Minimal {@link SaxEventInterpreter} implementation that simply
     * discards the events.  The real interpreter is not needed for this
     * test – we only want to exercise {@link EventPlayer#addEventsDynamically}.
     */
    private static final SaxEventInterpreter DUMMY_INTERPRETER = new SaxEventInterpreter() {
        @Override
        public void interpret(SaxEvent event) {
            // no‑op
        }
    };

    @Test
    public void testAddEventsDynamically() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare an initial event list that the EventPlayer will play.
        // -----------------------------------------------------------------
        List<SaxEvent> originalEvents = new ArrayList<>();

        // StartEvent(ElementPath elementPath, String name, String value,
        //           String namespaceURI, Attributes attributes, Locator locator)
        originalEvents.add(new StartEvent(
                new ElementPath(null, "orig"), // element path
                "orig",                        // name
                null,                          // value
                null,                          // namespaceURI
                (Attributes) null,             // attributes
                (Locator) null                 // locator
        ));

        // EndEvent(ElementPath elementPath, String name,
        //         String namespaceURI, Locator locator)
        originalEvents.add(new EndEvent(
                new ElementPath(null, "orig"),
                "orig",
                null,
                (Locator) null
        ));

        // -----------------------------------------------------------------
        // 2. Create the EventPlayer with the original list.
        // -----------------------------------------------------------------
        EventPlayer player = new EventPlayer(DUMMY_INTERPRETER, originalEvents);

        // -----------------------------------------------------------------
        // 3. Prepare a second list that will be added dynamically.
        // -----------------------------------------------------------------
        List<SaxEvent> dynamicEvents = new ArrayList<>();

        dynamicEvents.add(new StartEvent(
                new ElementPath(null, "dyn"),
                "dyn",
                null,
                null,
                (Attributes) null,
                (Locator) null
        ));

        dynamicEvents.add(new EndEvent(
                new ElementPath(null, "dyn"),
                "dyn",
                null,
                (Locator) null
        ));

        // -----------------------------------------------------------------
        // 4. Insert the dynamic events at offset 0 (i.e. before the next
        //    event to be processed). According to the contract of
        //    addEventsDynamically this should prepend the new events.
        // -----------------------------------------------------------------
        player.addEventsDynamically(dynamicEvents, 0);

        // -----------------------------------------------------------------
        // 5. Use reflection to obtain the internal event list that the
        //    player maintains. This field is package‑private in the real
        //    Logback source, but we treat it as private to keep the test
        //    robust against future visibility changes.
        // -----------------------------------------------------------------
        Field eventListField = EventPlayer.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> internalList = (List<SaxEvent>) eventListField.get(player);

        // -----------------------------------------------------------------
        // 6. Verify that the internal list now contains the dynamic events
        //    followed by the original ones, preserving order.
        // -----------------------------------------------------------------
        assertEquals("Total number of events after insertion",
                originalEvents.size() + dynamicEvents.size(),
                internalList.size());

        // Expected order: dyn start, dyn end, orig start, orig end
        assertSame("First event should be the dynamically added StartEvent",
                dynamicEvents.get(0), internalList.get(0));
        assertSame("Second event should be the dynamically added EndEvent",
                dynamicEvents.get(1), internalList.get(1));
        assertSame("Third event should be the original StartEvent",
                originalEvents.get(0), internalList.get(2));
        assertSame("Fourth event should be the original EndEvent",
                originalEvents.get(1), internalList.get(3));
    }
}
