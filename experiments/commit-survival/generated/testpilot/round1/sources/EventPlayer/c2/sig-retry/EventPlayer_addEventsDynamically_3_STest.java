package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_addEventsDynamically_3_STest {

    @Test
    public void testAddEventsDynamically() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build an initial event list that the EventPlayer will process.
        // -----------------------------------------------------------------
        // The constructors of the event classes require a few more arguments
        // (ElementPath, namespace, qName, Locator).  For the purpose of this
        // test the additional values can safely be null.
        StartEvent startRoot = new StartEvent(new ElementPath(),
                "root", null, null, null, null);
        BodyEvent bodyRoot = new BodyEvent("root-body", null);
        EndEvent endRoot = new EndEvent("root", null, null, null);

        List<SaxEvent> initialEvents = new ArrayList<>();
        initialEvents.add(startRoot);
        initialEvents.add(bodyRoot);
        initialEvents.add(endRoot);

        // -----------------------------------------------------------------
        // 2. Create the EventPlayer with the initial list.
        // -----------------------------------------------------------------
        // EventPlayer needs a SaxEventInterpreter; a mock is sufficient.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        EventPlayer player = new EventPlayer(mockInterpreter, initialEvents);

        // -----------------------------------------------------------------
        // 3. Manipulate the private 'currentIndex' so that the player is
        //    positioned *after* the first event (i.e. it will next process
        //    the BodyEvent).
        // -----------------------------------------------------------------
        Field currentIndexField = EventPlayer.class.getDeclaredField("currentIndex");
        currentIndexField.setAccessible(true);
        currentIndexField.setInt(player, 1); // points to bodyRoot

        // -----------------------------------------------------------------
        // 4. Prepare a list of events that will be injected dynamically.
        // -----------------------------------------------------------------
        // Use a mock Attributes instance – the concrete value is irrelevant
        // for the behaviour we are testing.
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        StartEvent startChild = new StartEvent(new ElementPath(),
                "child", null, null, mockAttrs, null);
        EndEvent endChild = new EndEvent("child", null, null, null);

        List<SaxEvent> dynamicEvents = new ArrayList<>();
        dynamicEvents.add(startChild);
        dynamicEvents.add(endChild);

        // -----------------------------------------------------------------
        // 5. Invoke the method under test.  An offset of 0 means “insert at
        //    the current processing position”.
        // -----------------------------------------------------------------
        player.addEventsDynamically(dynamicEvents, 0);

        // -----------------------------------------------------------------
        // 6. Retrieve the internal event list via reflection and verify the
        //    ordering and size.
        // -----------------------------------------------------------------
        Field eventListField = EventPlayer.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> resultingList = (List<SaxEvent>) eventListField.get(player);

        // Expected order after insertion:
        // 0: startRoot
        // 1: startChild   <-- inserted
        // 2: endChild     <-- inserted
        // 3: bodyRoot
        // 4: endRoot
        assertEquals("Event list size after dynamic insertion", 5, resultingList.size());
        assertSame(startRoot, resultingList.get(0));
        assertSame(startChild, resultingList.get(1));
        assertSame(endChild, resultingList.get(2));
        assertSame(bodyRoot, resultingList.get(3));
        assertSame(endRoot, resultingList.get(4));

        // -----------------------------------------------------------------
        // 7. The current index should remain unchanged – the player will now
        //    process the newly inserted startChild event next.
        // -----------------------------------------------------------------
        assertEquals("Current index should stay at the original position",
                1, currentIndexField.getInt(player));
    }
}
