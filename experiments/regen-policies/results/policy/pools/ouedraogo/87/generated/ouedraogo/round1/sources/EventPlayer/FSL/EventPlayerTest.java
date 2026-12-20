package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EventPlayerTest {

    /**
     * Helper method to create a minimal {@link SaxEventInterpreter} mock.
     * The real constructor requires several arguments; we pass {@code null}
     * for those that are not needed in the tests.
     */
    private SaxEventInterpreter mockInterpreter() {
        // The constructor of SaxEventInterpreter is public, so we can instantiate it.
        // Passing nulls is acceptable for the purpose of these unit tests because
        // the interpreter instance will never be used for its internal logic –
        // we will replace its behaviour with a Mockito spy.
        SaxEventInterpreter realInterpreter = new SaxEventInterpreter(
                (Context) null,
                (RuleStore) null,
                (ElementPath) null,
                new ArrayList<SaxEvent>()
        );
        // Spy the real instance so that we can verify method calls.
        return spy(realInterpreter);
    }

    @Test
    public void testGetCopyOfPlayerEventList_returnsIndependentCopy() {
        // Arrange
        List<SaxEvent> original = new ArrayList<>();
        StartEvent startEvent = mock(StartEvent.class);
        BodyEvent bodyEvent = mock(BodyEvent.class);
        original.add(startEvent);
        original.add(bodyEvent);

        EventPlayer player = new EventPlayer(mockInterpreter(), original);

        // Act
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // Assert – copy has same content but is a different object
        assertNotSame("Copy should be a different instance", original, copy);
        assertEquals("Copy should contain the same number of elements", original.size(), copy.size());
        assertEquals("First element should be the start event", startEvent, copy.get(0));
        assertEquals("Second element should be the body event", bodyEvent, copy.get(1));

        // Modifying the copy must not affect the original list
        copy.clear();
        assertEquals("Original list size must remain unchanged after modifying the copy",
                2, original.size());
    }

    @Test
    public void testPlayInvokesInterpreterMethodsInCorrectOrder() {
        // Arrange – create mock events
        StartEvent start1 = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);
        StartEvent start2 = mock(StartEvent.class);

        List<SaxEvent> events = new ArrayList<>();
        events.add(start1);
        events.add(body);
        events.add(end);
        events.add(start2);

        SaxEventInterpreter interpreter = mockInterpreter();

        EventPlayer player = new EventPlayer(interpreter, events);

        // Act
        player.play();

        // Assert – verify the interpreter received the right calls in order
        InOrder inOrder = inOrder(interpreter);
        inOrder.verify(interpreter).startElement(start1);
        inOrder.verify(interpreter).characters(body);
        inOrder.verify(interpreter).endElement(end);
        inOrder.verify(interpreter).startElement(start2);
        // No other interactions
        verifyNoMoreInteractions(interpreter);
    }

    @Test
    public void testAddEventsDynamicallyInsertsAtCorrectPosition() {
        // Arrange – initial list with two events
        StartEvent first = mock(StartEvent.class);
        EndEvent second = mock(EndEvent.class);
        List<SaxEvent> initial = new ArrayList<>();
        initial.add(first);
        initial.add(second);

        EventPlayer player = new EventPlayer(mockInterpreter(), initial);

        // New events to be inserted
        BodyEvent inserted1 = mock(BodyEvent.class);
        BodyEvent inserted2 = mock(BodyEvent.class);
        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(inserted1);
        toInsert.add(inserted2);

        // currentIndex is still 0 (nothing has been played yet)
        // offset = 1 means "after the first element"
        player.addEventsDynamically(toInsert, 1);

        // Act
        List<SaxEvent> resulting = player.getCopyOfPlayerEventList();

        // Assert – order must be: first, inserted1, inserted2, second
        assertEquals(4, resulting.size());
        assertSame(first, resulting.get(0));
        assertSame(inserted1, resulting.get(1));
        assertSame(inserted2, resulting.get(2));
        assertSame(second, resulting.get(3));
    }

    @Test
    public void testAddEventsDynamicallyWithZeroOffsetInsertsAtCurrentIndex() {
        // Arrange – start with a single event
        EndEvent only = mock(EndEvent.class);
        List<SaxEvent> initial = new ArrayList<>();
        initial.add(only);

        EventPlayer player = new EventPlayer(mockInterpreter(), initial);

        // Simulate that one element has already been processed by manually moving the index
        // (this is safe because currentIndex is package‑private)
        player.play(); // this will set currentIndex to size (1)
        // Reset currentIndex to 0 to test zero offset insertion before the first element
        // (using reflection to avoid changing visibility)
        try {
            java.lang.reflect.Field field = EventPlayer.class.getDeclaredField("currentIndex");
            field.setAccessible(true);
            field.setInt(player, 0);
        } catch (Exception e) {
            fail("Failed to reset currentIndex via reflection: " + e.getMessage());
        }

        // Events to insert
        StartEvent newStart = mock(StartEvent.class);
        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(newStart);

        // offset = 0 -> insert at currentIndex (0)
        player.addEventsDynamically(toInsert, 0);

        // Act
        List<SaxEvent> result = player.getCopyOfPlayerEventList();

        // Assert – newStart should now be the first element
        assertEquals(2, result.size());
        assertSame(newStart, result.get(0));
        assertSame(only, result.get(1));
    }
}
