package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventPlayer}.
 *
 * The tests are written from the perspective of three “experts”,
 * each contributing one test case per public method.  The final
 * suite aggregates all cases, covering typical usage, edge conditions,
 * and error scenarios.
 */
public class EventPlayerTest {

    private SaxEventInterpreter interpreter;
    private Context context;
    private RuleStore ruleStore;
    private ElementPath elementPath;

    @Before
    public void setUp() {
        // Context, RuleStore and ElementPath have public no‑arg constructors in the real library.
        // Using real instances keeps the test faithful to the requirement of not mocking library classes.
        context = new Context();
        ruleStore = new RuleStore();
        elementPath = new ElementPath();

        // The interpreter is the collaborator we want to verify interactions with.
        // It is a concrete class, therefore we can safely mock it with Mockito.
        interpreter = mock(SaxEventInterpreter.class);
    }

    /**
     * Expert 1 – test for {@link EventPlayer#getCopyOfPlayerEventList()}.
     *
     * Verifies that the returned list is a shallow copy (different object)
     * and that modifications to the copy do not affect the internal list.
     */
    @Test
    public void testGetCopyOfPlayerEventList_isCopyAndIndependent() {
        // arrange – create a simple list with two mocked events
        List<SaxEvent> original = new ArrayList<>();
        StartEvent start = mock(StartEvent.class);
        EndEvent end = mock(EndEvent.class);
        original.add(start);
        original.add(end);

        EventPlayer player = new EventPlayer(interpreter, original);

        // act – obtain a copy and mutate it
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        assertThat(copy, is(not(sameInstance(original))));
        assertThat(copy, contains(start, end));

        // mutate the copy
        copy.remove(0);
        copy.add(mock(BodyEvent.class));

        // assert – original list inside player must stay unchanged
        List<SaxEvent> internal = player.getCopyOfPlayerEventList();
        assertThat(internal, contains(start, end));
        // the mutated copy should be different
        assertThat(copy, not(equalTo(internal)));
    }

    /**
     * Expert 2 – test for {@link EventPlayer#play()}.
     *
     * Exercises the normal flow with a mixture of StartEvent, BodyEvent
     * and EndEvent and verifies that the interpreter receives the events
     * in the exact order they appear in the list.
     */
    @Test
    public void testPlay_callsInterpreterInCorrectOrder() {
        // arrange – a list containing one of each event type
        StartEvent start = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);
        List<SaxEvent> events = new ArrayList<>();
        events.add(start);
        events.add(body);
        events.add(end);

        EventPlayer player = new EventPlayer(interpreter, events);

        // act
        player.play();

        // assert – verify order and exact arguments
        InOrder inOrder = inOrder(interpreter);
        inOrder.verify(interpreter).startElement(start);
        inOrder.verify(interpreter).characters(body);
        inOrder.verify(interpreter).endElement(end);
        // no other interactions
        verifyNoMoreInteractions(interpreter);
    }

    /**
     * Expert 3 – test for {@link EventPlayer#addEventsDynamically(List, int)}.
     *
     * The test covers:
     *   • insertion at a positive offset while playback is in progress,
     *   • insertion with offset 0 (i.e. right after the current index),
     *   • handling of an illegal offset (expecting IndexOutOfBoundsException).
     */
    @Test
    public void testAddEventsDynamically_insertsAtCorrectPosition_andHandlesBadOffset() {
        // arrange – initial list with two start events
        StartEvent first = mock(StartEvent.class);
        StartEvent second = mock(StartEvent.class);
        List<SaxEvent> initial = new ArrayList<>();
        initial.add(first);
        initial.add(second);

        EventPlayer player = new EventPlayer(interpreter, initial);

        // We will start playing, stop after the first element, then insert.
        // To simulate “stop after first element”, we call play() on a sub‑list.
        // However, EventPlayer.play() always iterates to the end.
        // Instead we manually advance currentIndex to mimic the state after processing
        // the first element.
        player.play();               // consumes both elements (sets currentIndex = 2)
        // Reset currentIndex to a known state for the next part of the test.
        // Since currentIndex is package‑private, we can set it via reflection.
        try {
            java.lang.reflect.Field idxField = EventPlayer.class.getDeclaredField("currentIndex");
            idxField.setAccessible(true);
            idxField.setInt(player, 1); // pretend we have processed the first element only
        } catch (Exception e) {
            fail("Reflection failure while setting currentIndex: " + e);
        }

        // new events to add dynamically
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);
        List<SaxEvent> toAdd = new ArrayList<>();
        toAdd.add(body);
        toAdd.add(end);

        // act – insert with offset 0 (right after the element that has just been processed)
        player.addEventsDynamically(toAdd, 0);

        // assert – internal list order should be: first, body, end, second
        List<SaxEvent> afterInsert = player.getCopyOfPlayerEventList();
        assertThat(afterInsert, contains(first, body, end, second));

        // act – insert with a positive offset (e.g., 1) – after the newly added body
        BodyEvent anotherBody = mock(BodyEvent.class);
        List<SaxEvent> another = Collections.singletonList(anotherBody);
        player.addEventsDynamically(another, 1); // index = currentIndex + 1 = 2

        // expected order: first, body, anotherBody, end, second
        List<SaxEvent> finalList = player.getCopyOfPlayerEventList();
        assertThat(finalList, contains(first, body, anotherBody, end, second));

        // error scenario – illegal offset (e.g., -5)
        try {
            player.addEventsDynamically(Collections.emptyList(), -5);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // success
        }
    }

    /**
     * Additional edge‑case test: playing with an empty event list should simply
     * complete without invoking any interpreter methods.
     */
    @Test
    public void testPlayWithEmptyListDoesNothing() {
        EventPlayer player = new EventPlayer(interpreter, Collections.emptyList());
        player.play();
        verifyZeroInteractions(interpreter);
    }
}
