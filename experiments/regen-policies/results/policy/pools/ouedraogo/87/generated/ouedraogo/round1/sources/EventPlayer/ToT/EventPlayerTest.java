package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Before;
import org.junit.Test;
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
 * The tests cover:
 * <ul>
 *   <li>Correct copying semantics of {@code getCopyOfPlayerEventList()}</li>
 *   <li>Proper dispatch of {@link StartEvent}, {@link BodyEvent} and {@link EndEvent}
 *       to the {@link SaxEventInterpreter} during {@code play()}</li>
 *   <li>Behaviour of {@code play()} with an empty event list</li>
 *   <li>Dynamic insertion of events with {@code addEventsDynamically()}</li>
 *   <li>Edge‑cases for the offset argument (negative, zero, out‑of‑range)</li>
 * </ul>
 *
 * Real objects are used wherever possible; only the heavy‑weight collaborators
 * {@link Context}, {@link RuleStore} and {@link ElementPath} are mocked because
 * they are not part of the exercise's public API. All {@link SaxEvent} subclasses
 * are also mocked – they are concrete classes, therefore Mockito can safely
 * create instances that preserve the {@code instanceof} checks performed by
 * {@link EventPlayer#play()}.
 */
public class EventPlayerTest {

    // collaborators needed to build a real SaxEventInterpreter
    private Context mockContext;
    private RuleStore mockRuleStore;
    private ElementPath mockElementPath;

    // a spy of the interpreter – we want to verify the calls that EventPlayer makes
    private SaxEventInterpreter interpreterSpy;

    @Before
    public void setUp() {
        mockContext = mock(Context.class);
        mockRuleStore = mock(RuleStore.class);
        mockElementPath = mock(ElementPath.class);

        // the interpreter itself is a real object; we later wrap it in a spy
        SaxEventInterpreter realInterpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                new ArrayList<>());   // the interpreter keeps its own event list – not used here
        interpreterSpy = spy(realInterpreter);
    }

    /**
     * Verify that {@code getCopyOfPlayerEventList()} returns a shallow copy
     * of the internal list – modifications to the original list must not affect
     * the returned list and vice‑versa.
     */
    @Test
    public void testGetCopyOfPlayerEventList_isACopy() {
        // arrange
        List<SaxEvent> original = new ArrayList<>();
        original.add(mock(StartEvent.class));
        original.add(mock(BodyEvent.class));
        EventPlayer player = new EventPlayer(interpreterSpy, original);

        // act
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // assert – copy is equal in content but not the same instance
        assertThat(copy, is(not(sameInstance(original))));
        assertThat(copy, containsInAnyOrder(original.toArray()));

        // mutate original and ensure copy does not change
        original.clear();
        assertThat(copy, is(not(empty()))); // copy still holds the two events
    }

    /**
     * Normal flow: a StartEvent, a BodyEvent and an EndEvent are played.
     * The interpreter must receive exactly one call per event type and in the
     * same order as they appear in the list.
     */
    @Test
    public void testPlay_dispatchesAllEventTypesInOrder() {
        // arrange
        StartEvent start = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);

        List<SaxEvent> events = new ArrayList<>();
        Collections.addAll(events, start, body, end);

        EventPlayer player = new EventPlayer(interpreterSpy, events);

        // act
        player.play();

        // assert – verify ordering
        InOrder inOrder = inOrder(interpreterSpy);
        inOrder.verify(interpreterSpy).startElement(start);
        inOrder.verify(interpreterSpy).characters(body);
        inOrder.verify(interpreterSpy).endElement(end);
        inOrder.verifyNoMoreInteractions();

        // also assert that the internal index ends at the size of the list
        assertEquals(events.size(), player.currentIndex);
    }

    /**
     * Edge case: playing an empty event list must not throw and must not
     * interact with the interpreter.
     */
    @Test
    public void testPlay_withEmptyListDoesNothing() {
        // arrange
        EventPlayer player = new EventPlayer(interpreterSpy, new ArrayList<>());

        // act
        player.play();

        // assert – no interaction with the interpreter
        verifyZeroInteractions(interpreterSpy);
        assertEquals(0, player.currentIndex);
    }

    /**
     * Verify that {@code addEventsDynamically} inserts the supplied events at
     * the correct position (currentIndex + offset) and that the internal list
     * reflects the expected ordering afterwards.
     */
    @Test
    public void testAddEventsDynamically_insertsAtCorrectPosition() {
        // arrange – initial list: [A, B, C]
        StartEvent a = mock(StartEvent.class);
        BodyEvent b = mock(BodyEvent.class);
        EndEvent c = mock(EndEvent.class);
        List<SaxEvent> initial = new ArrayList<>();
        Collections.addAll(initial, a, b, c);

        EventPlayer player = new EventPlayer(interpreterSpy, initial);

        // simulate that play has processed the first two events
        player.currentIndex = 2; // points after B

        // events to insert: [X, Y]
        StartEvent x = mock(StartEvent.class);
        EndEvent y = mock(EndEvent.class);
        List<SaxEvent> toInsert = new ArrayList<>();
        Collections.addAll(toInsert, x, y);

        // act – offset 0 means insert right after currentIndex (i.e. before C)
        player.addEventsDynamically(toInsert, 0);

        // assert – expected order: A, B, X, Y, C
        List<SaxEvent> expected = new ArrayList<>();
        Collections.addAll(expected, a, b, x, y, c);
        assertThat(player.saxEvents, is(expected));
    }

    /**
     * Adding with a negative offset results in an {@link IndexOutOfBoundsException}
     * because the calculated insertion index is negative.
     */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamically_negativeOffsetThrows() {
        // arrange
        EventPlayer player = new EventPlayer(interpreterSpy, new ArrayList<>());
        player.currentIndex = 0;

        // act
        player.addEventsDynamically(Collections.singletonList(mock(StartEvent.class)), -1);
        // exception is expected
    }

    /**
     * Adding with an offset that pushes the insertion point beyond the end of the
     * list also throws {@link IndexOutOfBoundsException}.
     */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamically_offsetBeyondSizeThrows() {
        // arrange – list has one element
        List<SaxEvent> list = new ArrayList<>();
        list.add(mock(BodyEvent.class));
        EventPlayer player = new EventPlayer(interpreterSpy, list);
        player.currentIndex = 0; // insertion point will be 0 + 5 = 5 (out of bounds)

        // act
        player.addEventsDynamically(Collections.singletonList(mock(EndEvent.class)), 5);
        // exception is expected
    }
}
