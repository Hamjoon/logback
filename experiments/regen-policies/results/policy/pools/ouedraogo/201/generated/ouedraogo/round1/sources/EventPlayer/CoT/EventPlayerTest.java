package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link EventPlayer}.
 *
 * The public API of {@code EventPlayer} is:
 *
 * <ul>
 *   <li>{@code List<SaxEvent> getCopyOfPlayerEventList()}</li>
 *   <li>{@code void play()}</li>
 *   <li>{@code void addEventsDynamically(List<SaxEvent> eventList, int offset)}</li>
 * </ul>
 *
 * The tests cover normal behaviour, edge‑cases and expected exceptions.
 */
public class EventPlayerTest {

    private SaxEventInterpreter interpreterMock;
    private List<SaxEvent> initialEvents;
    private EventPlayer player;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // Use a Mockito mock for the interpreter – it is a concrete class,
        // therefore allowed by the “do not mock abstract classes or interfaces” rule.
        interpreterMock = mock(SaxEventInterpreter.class);

        // start with an empty list; individual tests will populate as needed
        initialEvents = new ArrayList<>();
        player = new EventPlayer(interpreterMock, initialEvents);
    }

    /**
     * ----------------------------------------------------------------------
     * LIST OF PUBLIC METHODS (extracted from the source)
     * ----------------------------------------------------------------------
     *
     * <pre>
     * public List<SaxEvent> getCopyOfPlayerEventList()
     * public void play()
     * public void addEventsDynamically(List<SaxEvent> eventList, int offset)
     * </pre>
     */

    // ----------------------------------------------------------------------
    // BASIC FUNCTIONALITY TESTS
    // ----------------------------------------------------------------------

    @Test
    public void getCopyOfPlayerEventList_returnsCopyNotReference() {
        // arrange
        StartEvent start = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);
        initialEvents.add(start);
        initialEvents.add(body);
        initialEvents.add(end);

        // act
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // assert – the copy contains the same elements …
        assertThat(copy, contains(start, body, end));
        // … but it is a different list instance
        assertNotSame(initialEvents, copy);
        // modifications to the copy must not affect the original list
        copy.remove(0);
        assertEquals(3, initialEvents.size());
        assertEquals(2, copy.size());
    }

    @Test
    public void play_invokesInterpreterMethodsInCorrectOrder() {
        // arrange – three different event types
        StartEvent start = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);
        Collections.addAll(initialEvents, start, body, end);
        // re‑create the player so that its internal list reference points to the populated list
        player = new EventPlayer(interpreterMock, initialEvents);

        // act
        player.play();

        // assert – verify correct interpreter callbacks and order
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(start);
        inOrder.verify(interpreterMock).characters(body);
        inOrder.verify(interpreterMock).endElement(end);
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    public void play_withEmptyEventListDoesNothing() {
        // act – player already constructed with an empty list
        player.play();

        // assert – no interaction with the interpreter
        verifyZeroInteractions(interpreterMock);
    }

    @Test
    public void addEventsDynamically_insertsAtCorrectPosition() {
        // arrange – existing events
        StartEvent start1 = mock(StartEvent.class);
        EndEvent end1 = mock(EndEvent.class);
        Collections.addAll(initialEvents, start1, end1);
        player = new EventPlayer(interpreterMock, initialEvents);

        // new events to insert
        BodyEvent body = mock(BodyEvent.class);
        StartEvent start2 = mock(StartEvent.class);
        List<SaxEvent> toInsert = new ArrayList<>();
        Collections.addAll(toInsert, body, start2);

        // set currentIndex to 1 (i.e. after the first element)
        // we simulate this by calling play() once on a single‑element list,
        // then manually adjust the field via reflection (allowed for testing private state)
        // but to keep the test simple we directly set the field using reflection:
        try {
            java.lang.reflect.Field idxField = EventPlayer.class.getDeclaredField("currentIndex");
            idxField.setAccessible(true);
            idxField.setInt(player, 1);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // act – insert with offset 0 (i.e. right after currentIndex)
        player.addEventsDynamically(toInsert, 0);

        // assert – order should be: start1, body, start2, end1
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        assertThat(copy, contains(start1, body, start2, end1));
    }

    // ----------------------------------------------------------------------
    // EDGE CASE & EXCEPTION TESTS
    // ----------------------------------------------------------------------

    @Test
    public void constructor_withNullEventList_throwsNullPointerException() {
        thrown.expect(NullPointerException.class);
        new EventPlayer(interpreterMock, null);
    }

    @Test
    public void addEventsDynamically_withNullEventList_throwsNullPointerException() {
        thrown.expect(NullPointerException.class);
        player.addEventsDynamically(null, 0);
    }

    @Test
    public void addEventsDynamically_withNegativeOffset_throwsIndexOutOfBoundsException() {
        // arrange – non‑empty list so that currentIndex = 0
        StartEvent start = mock(StartEvent.class);
        initialEvents.add(start);
        player = new EventPlayer(interpreterMock, initialEvents);

        List<SaxEvent> extra = Collections.singletonList(mock(BodyEvent.class));

        thrown.expect(IndexOutOfBoundsException.class);
        player.addEventsDynamically(extra, -1);
    }

    @Test
    public void addEventsDynamically_offsetBeyondListSize_throwsIndexOutOfBoundsException() {
        // arrange – empty list, currentIndex = 0
        List<SaxEvent> extra = Collections.singletonList(mock(EndEvent.class));

        thrown.expect(IndexOutOfBoundsException.class);
        // offset 5 would try to insert at index 5 which is > size (0)
        player.addEventsDynamically(extra, 5);
    }

    @Test
    public void play_ignoresUnknownSaxEventSubtypes() {
        // arrange – a concrete SaxEvent that is not StartEvent, BodyEvent or EndEvent
        SaxEvent unknown = mock(SaxEvent.class);
        initialEvents.add(unknown);
        player = new EventPlayer(interpreterMock, initialEvents);

        // act
        player.play();

        // assert – no interaction with interpreter because the event type is not recognised
        verifyZeroInteractions(interpreterMock);
    }

    @Test
    public void play_continuesAfterExceptionFromInterpreter() {
        // arrange – two start events; make the interpreter throw on the first call
        StartEvent start1 = mock(StartEvent.class);
        StartEvent start2 = mock(StartEvent.class);
        Collections.addAll(initialEvents, start1, start2);
        player = new EventPlayer(interpreterMock, initialEvents);

        doThrow(new RuntimeException("simulated")).when(interpreterMock).startElement(start1);
        // second call should succeed
        // act
        try {
            player.play();
            fail("Expected RuntimeException to propagate");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("simulated"));
        }

        // verify that the second element was still processed after the exception
        verify(interpreterMock).startElement(start2);
    }
}
