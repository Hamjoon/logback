package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class EventPlayerTest {

    private SaxEventInterpreter interpreterMock;
    private List<SaxEvent> initialEvents;
    private EventPlayer player;

    @Before
    public void setUp() {
        // Mockito mock for the concrete interpreter class (allowed by the rules)
        interpreterMock = mock(SaxEventInterpreter.class);
        initialEvents = new ArrayList<>();
        player = new EventPlayer(interpreterMock, initialEvents);
    }

    /* -------------------------------------------------
       1. Tests for getCopyOfPlayerEventList()
       ------------------------------------------------- */

    @Test
    public void getCopyOfPlayerEventList_ReturnsCopyWithSameElements() {
        // arrange
        StartEvent se1 = mock(StartEvent.class);
        BodyEvent be1 = mock(BodyEvent.class);
        initialEvents.add(se1);
        initialEvents.add(be1);

        // act
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // assert
        assertThat(copy, is(not(sameInstance(initialEvents))));
        assertThat(copy, contains(se1, be1));
    }

    @Test
    public void getCopyOfPlayerEventList_EmptyList_ReturnsEmptyCopy() {
        // act
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // assert
        assertTrue(copy.isEmpty());
        assertThat(copy, is(not(sameInstance(initialEvents))));
    }

    /* -------------------------------------------------
       2. Tests for play()
       ------------------------------------------------- */

    @Test
    public void play_InvokesInterpreterMethodsInCorrectOrder() {
        // arrange
        StartEvent start = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);
        Collections.addAll(initialEvents, start, body, end);

        // act
        player.play();

        // assert – order matters
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(start);
        inOrder.verify(interpreterMock).characters(body);
        inOrder.verify(interpreterMock).endElement(end);
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    public void play_EmptyEventList_NoInterpreterCalls() {
        // act
        player.play();

        // assert
        verifyZeroInteractions(interpreterMock);
    }

    @Test(expected = NullPointerException.class)
    public void play_NullInterpreter_ThrowsNPE() {
        // arrange
        EventPlayer playerWithNull = new EventPlayer(null, new ArrayList<>());
        playerWithNull.play(); // should NPE when interpreter.startElement(...) is attempted
    }

    @Test
    public void play_ContainsUnknownSaxEvent_Ignored() {
        // arrange
        SaxEvent unknown = mock(SaxEvent.class); // not a Start/Body/End
        StartEvent start = mock(StartEvent.class);
        initialEvents.add(unknown);
        initialEvents.add(start);

        // act
        player.play();

        // assert – only startElement should be called, unknown is ignored
        verify(interpreterMock, times(1)).startElement(start);
        verifyNoMoreInteractions(interpreterMock);
    }

    /* -------------------------------------------------
       3. Tests for addEventsDynamically()
       ------------------------------------------------- */

    @Test
    public void addEventsDynamically_InsertsAtCorrectPosition() {
        // arrange: two initial events
        StartEvent first = mock(StartEvent.class);
        EndEvent second = mock(EndEvent.class);
        initialEvents.add(first);
        initialEvents.add(second);

        // simulate that play() has already advanced to index 0
        // (the player starts with currentIndex = 0; we call play() once to move it)
        player.play(); // does nothing but leaves currentIndex == 0

        // event to insert
        BodyEvent toInsert = mock(BodyEvent.class);
        List<SaxEvent> insertList = Collections.singletonList(toInsert);

        // act
        player.addEventsDynamically(insertList, 1); // insert after first element

        // assert – list order should be: first, toInsert, second
        assertThat(initialEvents, contains(first, toInsert, second));
    }

    @Test
    public void addEventsDynamically_EmptyInsert_NoChange() {
        // arrange
        StartEvent only = mock(StartEvent.class);
        initialEvents.add(only);
        player.play(); // advance currentIndex to 0

        // act
        player.addEventsDynamically(Collections.emptyList(), 0);

        // assert
        assertThat(initialEvents, contains(only));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void addEventsDynamically_NegativeOffset_ThrowsIOOBE() {
        // arrange
        player.play(); // currentIndex == 0
        List<SaxEvent> dummy = Collections.singletonList(mock(StartEvent.class));

        // act
        player.addEventsDynamically(dummy, -1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void addEventsDynamically_OffsetBeyondSize_ThrowsIOOBE() {
        // arrange
        player.play(); // currentIndex == 0
        List<SaxEvent> dummy = Collections.singletonList(mock(BodyEvent.class));

        // act – list size is 0, currentIndex+offset = 5 is out of bounds
        player.addEventsDynamically(dummy, 5);
    }

    @Test(expected = NullPointerException.class)
    public void addEventsDynamically_NullInsert_ThrowsNPE() {
        // arrange
        player.play(); // currentIndex == 0

        // act
        player.addEventsDynamically(null, 0);
    }
}
