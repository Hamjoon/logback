package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

/**
 * Tests the {@link EventPlayer#addEventsDynamically(List, int)} method.
 *
 * The test creates an {@link EventPlayer} with a pre‑populated internal event list,
 * injects a new list of events at a given offset and then verifies that the internal
 * list reflects the expected ordering.
 *
 * The internal {@code eventList} field is accessed via reflection because it is
 * package‑private in the production code.
 */
public class EventPlayer_addEventsDynamically_3_STest {

    @Test
    public void testAddEventsDynamically() {
        // --------------------------------------------------------------------
        // Arrange – create a player and initialise its internal event list
        // --------------------------------------------------------------------
        // mock the required SaxEventInterpreter (the player does not use it in this test)
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        // create the player with an empty initial list; we will replace it via reflection
        EventPlayer player = new EventPlayer(interpreter, new ArrayList<>());

        // mock three distinct SaxEvent instances
        SaxEvent first  = Mockito.mock(SaxEvent.class);
        SaxEvent second = Mockito.mock(SaxEvent.class);
        SaxEvent third  = Mockito.mock(SaxEvent.class); // will be inserted dynamically

        // initialise the internal list with two events: first, second
        List<SaxEvent> initialList = new ArrayList<>(Arrays.asList(first, second));

        try {
            Field eventListField = EventPlayer.class.getDeclaredField("eventList");
            eventListField.setAccessible(true);
            eventListField.set(player, initialList);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set up EventPlayer internal state: " + e);
        }

        // --------------------------------------------------------------------
        // Act – add a new event list dynamically at offset 1 (between first & second)
        // --------------------------------------------------------------------
        List<SaxEvent> toAdd = Arrays.asList(third);
        player.addEventsDynamically(toAdd, 1);

        // --------------------------------------------------------------------
        // Assert – the internal list should now be: first, third, second
        // --------------------------------------------------------------------
        try {
            Field eventListField = EventPlayer.class.getDeclaredField("eventList");
            eventListField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<SaxEvent> resultingList = (List<SaxEvent>) eventListField.get(player);

            // Verify size and exact ordering
            assertThat("Event list size after dynamic addition", resultingList.size(), is(3));
            assertThat("Event ordering after dynamic addition", resultingList, contains(first, third, second));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect EventPlayer internal state after invocation: " + e);
        }
    }
}
