package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.junit.Before;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class EventPlayerTest {

    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        // SaxEventInterpreter is a concrete class; we can safely mock it with Mockito.
        mockInterpreter = mock(SaxEventInterpreter.class);
    }

    /**
     * Verify that {@link EventPlayer#getCopyOfPlayerEventList()} returns a *new* list
     * containing the same elements but not the same reference as the internal list.
     * Mutating the original list after the call must not affect the returned copy.
     */
    @Test
    public void testGetCopyOfPlayerEventList_isCopy() {
        // ----- arrange -------------------------------------------------------
        List<SaxEvent> original = new ArrayList<>();
        StartEvent start = mock(StartEvent.class);
        original.add(start);

        EventPlayer player = new EventPlayer(mockInterpreter, original);

        // ----- act -----------------------------------------------------------
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // ----- assert --------------------------------------------------------
        assertThat(copy, is(not(sameInstance(original))));
        assertThat(copy, hasSize(1));
        assertThat(copy.get(0), is(sameInstance(start)));

        // mutate original and ensure copy stays unchanged
        EndEvent end = mock(EndEvent.class);
        original.add(end);
        assertThat(original, hasSize(2));
        assertThat(copy, hasSize(1));
    }

    /**
     * Verify that {@link EventPlayer#play()} iterates over the event list and
     * delegates each event to the correct method of {@link SaxEventInterpreter}.
     * The verification also checks the order of calls.
     */
    @Test
    public void testPlay_delegatesToInterpreterInCorrectOrder() {
        // ----- arrange -------------------------------------------------------
        StartEvent startEvent = mock(StartEvent.class);
        BodyEvent bodyEvent = mock(BodyEvent.class);
        EndEvent endEvent = mock(EndEvent.class);

        List<SaxEvent> events = Arrays.<SaxEvent>asList(startEvent, bodyEvent, endEvent);
        EventPlayer player = new EventPlayer(mockInterpreter, events);

        // ----- act -----------------------------------------------------------
        player.play();

        // ----- assert --------------------------------------------------------
        InOrder inOrder = inOrder(mockInterpreter);
        inOrder.verify(mockInterpreter).startElement(startEvent);
        inOrder.verify(mockInterpreter).characters(bodyEvent);
        inOrder.verify(mockInterpreter).endElement(endEvent);
        // No other interactions
        verifyNoMoreInteractions(mockInterpreter);
    }

    /**
     * Verify that {@link EventPlayer#addEventsDynamically(List, int)} inserts the
     * supplied events at the position {@code currentIndex + offset}.
     * The test sets {@code currentIndex} via reflection to simulate a partially
     * processed event list.
     */
    @Test
    public void testAddEventsDynamically_insertsAtCurrentIndexPlusOffset() throws Exception {
        // ----- arrange -------------------------------------------------------
        StartEvent first = mock(StartEvent.class);
        EndEvent last = mock(EndEvent.class);
        List<SaxEvent> initial = new ArrayList<>(Arrays.<SaxEvent>asList(first, last));

        EventPlayer player = new EventPlayer(mockInterpreter, initial);

        // Simulate that the player has already processed the first element.
        // The field is package‑private, so we can set it via reflection.
        Field idxField = EventPlayer.class.getDeclaredField("currentIndex");
        idxField.setAccessible(true);
        idxField.setInt(player, 1); // currentIndex == 1

        // New events to be added dynamically.
        BodyEvent dynamic = mock(BodyEvent.class);
        List<SaxEvent> toAdd = Arrays.<SaxEvent>asList(dynamic);

        // ----- act -----------------------------------------------------------
        player.addEventsDynamically(toAdd, 0); // offset 0 → insert right after index 1

        // ----- assert --------------------------------------------------------
        List<SaxEvent> resulting = player.getCopyOfPlayerEventList();
        assertThat(resulting, hasSize(3));
        // Expected order: first, dynamic, last
        assertThat(resulting.get(0), is(sameInstance(first)));
        assertThat(resulting.get(1), is(sameInstance(dynamic)));
        assertThat(resulting.get(2), is(sameInstance(last)));
    }

    /**
     * Edge case: call {@code addEventsDynamically} with a negative offset.
     * The method should behave like {@link List#addAll(int,java.util.Collection)}
     * and throw {@link IndexOutOfBoundsException} when the calculated position
     * is invalid.
     */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamically_negativeOffsetThrows() {
        // ----- arrange -------------------------------------------------------
        EventPlayer player = new EventPlayer(mockInterpreter, new ArrayList<SaxEvent>());

        // currentIndex is 0 by default; offset -1 makes insertion index -1.
        List<SaxEvent> extra = Arrays.<SaxEvent>asList(mock(StartEvent.class));

        // ----- act -----------------------------------------------------------
        player.addEventsDynamically(extra, -1);
        // ----- assert --------------------------------------------------------
        // exception expected
    }

    /**
     * Edge case: calling {@code play()} on an empty event list must not
     * interact with the interpreter at all.
     */
    @Test
    public void testPlay_emptyList_noInteraction() {
        // ----- arrange -------------------------------------------------------
        EventPlayer player = new EventPlayer(mockInterpreter, new ArrayList<SaxEvent>());

        // ----- act -----------------------------------------------------------
        player.play();

        // ----- assert --------------------------------------------------------
        verifyZeroInteractions(mockInterpreter);
    }
}
