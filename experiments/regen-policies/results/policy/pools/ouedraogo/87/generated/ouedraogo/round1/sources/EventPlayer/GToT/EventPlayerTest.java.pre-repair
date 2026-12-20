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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EventPlayerTest {

    /** --------------------------------------------------------------------
     *  A tiny concrete interpreter that records the calls made by EventPlayer.
     *  ----------------------------------------------------------------- */
    private static class RecordingInterpreter extends SaxEventInterpreter {

        final List<String> callLog = new ArrayList<>();

        public RecordingInterpreter() {
            // All arguments are allowed to be null for the purpose of this test.
            super(null, null, null, Collections.emptyList());
        }

        @Override
        public void startElement(StartEvent se) {
            callLog.add("start:" + se);
        }

        @Override
        public void characters(BodyEvent be) {
            callLog.add("body:" + be);
        }

        @Override
        public void endElement(EndEvent ee) {
            callLog.add("end:" + ee);
        }

        public List<String> getCallLog() {
            return callLog;
        }
    }

    private RecordingInterpreter interpreter;
    private List<SaxEvent> initialEvents;
    private EventPlayer player;

    @Before
    public void setUp() {
        interpreter = new RecordingInterpreter();
        initialEvents = new ArrayList<>();
        player = new EventPlayer(interpreter, initialEvents);
    }

    /** ---------------------------  getCopyOfPlayerEventList  --------------------------- */
    @Test
    public void getCopyOfPlayerEventList_returnsCopyNotReference() {
        // arrange – fill the internal list with two dummy events
        StartEvent start = new StartEvent(null, null, null);
        EndEvent end   = new EndEvent(null, null);
        initialEvents.add(start);
        initialEvents.add(end);

        // act
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // assert – same content
        assertEquals(initialEvents, copy);
        // assert – different object
        assertNotSame(initialEvents, copy);

        // mutate the copy and verify the internal list stays unchanged
        copy.clear();
        assertEquals(2, initialEvents.size());
    }

    @Test
    public void getCopyOfPlayerEventList_onEmptyList_returnsEmptyList() {
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        assertTrue(copy.isEmpty());
    }

    /** ------------------------------------  play  ------------------------------------ */
    @Test
    public void play_invokesInterpreterMethodsInCorrectOrder() {
        // arrange – one of each event type
        StartEvent start = new StartEvent(null, null, null);
        BodyEvent body   = new BodyEvent(null, null);
        EndEvent end     = new EndEvent(null, null);
        initialEvents.add(start);
        initialEvents.add(body);
        initialEvents.add(end);

        // act
        player.play();

        // assert – three calls, correct order
        List<String> log = interpreter.getCallLog();
        assertEquals(3, log.size());
        assertTrue(log.get(0).startsWith("start:"));
        assertTrue(log.get(1).startsWith("body:"));
        assertTrue(log.get(2).startsWith("end:"));
    }

    @Test
    public void play_withEmptyEventList_doesNotThrowAndNoCalls() {
        // act – nothing to do, just ensure no exception
        player.play();
        assertTrue(interpreter.getCallLog().isEmpty());
    }

    /** --------------------------  addEventsDynamically  -------------------------- */
    @Test
    public void addEventsDynamically_insertsAtCurrentIndexPlusOffset() throws Exception {
        // arrange – initial list: [A, B]
        StartEvent a = new StartEvent(null, null, null);
        EndEvent   b = new EndEvent(null, null);
        initialEvents.add(a);
        initialEvents.add(b);

        // simulate that the player has already processed the first element
        setCurrentIndex(player, 1);   // currentIndex = 1

        // the event we will insert
        BodyEvent newEvent = new BodyEvent(null, null);
        List<SaxEvent> toAdd = Collections.singletonList(newEvent);

        // act
        player.addEventsDynamically(toAdd, 0); // insert right after index 1‑1 = 0

        // assert – final order must be [A, newEvent, B]
        List<SaxEvent> resulting = player.getCopyOfPlayerEventList();
        assertEquals(3, resulting.size());
        assertSame(a, resulting.get(0));
        assertSame(newEvent, resulting.get(1));
        assertSame(b, resulting.get(2));
    }

    @Test(expected = NullPointerException.class)
    public void addEventsDynamically_nullEventList_throwsNPE() {
        player.addEventsDynamically(null, 0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void addEventsDynamically_offsetLeadsToNegativeIndex_throwsIOOBE() throws Exception {
        // currentIndex is 0, offset = -1 → insertion index = -1
        player.addEventsDynamically(Collections.emptyList(), -1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void addEventsDynamically_offsetBeyondSize_throwsIOOBE() throws Exception {
        // currentIndex = 0, list empty, offset = 5 → index 5 out of bounds
        player.addEventsDynamically(Collections.emptyList(), 5);
    }

    /** --------------------------------------------------------------------
     *  Helper – use reflection to set the package‑private field `currentIndex`.
     *  ----------------------------------------------------------------- */
    private static void setCurrentIndex(EventPlayer p, int value) throws Exception {
        Field f = EventPlayer.class.getDeclaredField("currentIndex");
        f.setAccessible(true);
        f.setInt(p, value);
    }
}
