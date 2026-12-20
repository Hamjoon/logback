package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventPlayer}.
 *
 * The tests avoid mocking the core Logback classes (they are concrete) and
 * instead use a small concrete subclass of {@link SaxEventInterpreter} that
 * records the invocations performed by {@link EventPlayer#play()}.
 *
 * The test class lives in the same package as the production code so that it
 * can access the package‑private fields {@code currentIndex} and {@code saxEvents}
 * directly.
 */
public class EventPlayerTest {

    /**
     * A tiny concrete interpreter that merely records the events it receives.
     * All other methods of {@link SaxEventInterpreter} are inherited unchanged.
     */
    private static class RecordingInterpreter extends SaxEventInterpreter {

        final List<StartEvent> startCalls = new ArrayList<>();
        final List<BodyEvent> bodyCalls = new ArrayList<>();
        final List<EndEvent> endCalls = new ArrayList<>();

        RecordingInterpreter(Context context,
                             RuleStore ruleStore,
                             ElementPath elementPath,
                             List<SaxEvent> saxEvents) {
            super(context, ruleStore, elementPath, saxEvents);
        }

        @Override
        public void startElement(StartEvent se) {
            startCalls.add(se);
        }

        @Override
        public void characters(BodyEvent be) {
            bodyCalls.add(be);
        }

        @Override
        public void endElement(EndEvent ee) {
            endCalls.add(ee);
        }
    }

    /**
     * Helper that creates a fresh {@link EventPlayer} together with a
     * {@link RecordingInterpreter}.  The interpreter receives an empty initial
     * event list – the player will own the list we pass in.
     */
    private static class Fixture {
        final RecordingInterpreter interpreter;
        final EventPlayer player;
        final List<SaxEvent> eventList = new ArrayList<>();

        Fixture() {
            Context ctx = new Context();                 // default constructor – works for test purposes
            RuleStore rs = new RuleStore();              // default constructor
            ElementPath ep = new ElementPath();          // default constructor
            interpreter = new RecordingInterpreter(ctx, rs, ep, eventList);
            player = new EventPlayer(interpreter, eventList);
        }
    }

    @Test
    public void getCopyOfPlayerEventListReturnsIndependentCopy() {
        Fixture f = new Fixture();

        // populate the internal list with two dummy events
        StartEvent se1 = new StartEvent(); // assume a no‑arg constructor exists for test purposes
        EndEvent   ee1 = new EndEvent();   // likewise
        f.eventList.add(se1);
        f.eventList.add(ee1);

        // obtain a copy and mutate it
        List<SaxEvent> copy = f.player.getCopyOfPlayerEventList();
        assertEquals(2, copy.size());
        copy.remove(0);               // remove one element from the copy
        copy.add(new BodyEvent());    // add a different element

        // original list must stay unchanged
        assertEquals(2, f.eventList.size());
        assertSame(se1, f.eventList.get(0));
        assertSame(ee1, f.eventList.get(1));
    }

    @Test
    public void playDispatchesEventsToInterpreterInCorrectOrder() {
        Fixture f = new Fixture();

        // create three distinct mock events – Mockito is allowed for concrete classes
        StartEvent start = org.mockito.Mockito.mock(StartEvent.class);
        BodyEvent body   = org.mockito.Mockito.mock(BodyEvent.class);
        EndEvent end     = org.mockito.Mockito.mock(EndEvent.class);
        // also add a plain SaxEvent that should be ignored
        SaxEvent generic = org.mockito.Mockito.mock(SaxEvent.class);

        // order: start, body, generic, end
        f.eventList.add(start);
        f.eventList.add(body);
        f.eventList.add(generic);
        f.eventList.add(end);

        // run the player
        f.player.play();

        // verify that only the three concrete types triggered calls
        assertEquals(1, f.interpreter.startCalls.size());
        assertSame(start, f.interpreter.startCalls.get(0));

        assertEquals(1, f.interpreter.bodyCalls.size());
        assertSame(body, f.interpreter.bodyCalls.get(0));

        assertEquals(1, f.interpreter.endCalls.size());
        assertSame(end, f.interpreter.endCalls.get(0));
    }

    @Test
    public void addEventsDynamicallyInsertsAtCalculatedPosition() {
        Fixture f = new Fixture();

        // initial list: [A, B, C]
        StartEvent a = org.mockito.Mockito.mock(StartEvent.class);
        BodyEvent  b = org.mockito.Mockito.mock(BodyEvent.class);
        EndEvent   c = org.mockito.Mockito.mock(EndEvent.class);
        f.eventList.add(a);
        f.eventList.add(b);
        f.eventList.add(c);

        // simulate that the player has already processed the first element
        f.player.currentIndex = 0; // points at 'A'

        // list to insert: [X, Y]
        StartEvent x = org.mockito.Mockito.mock(StartEvent.class);
        EndEvent   y = org.mockito.Mockito.mock(EndEvent.class);
        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(x);
        toInsert.add(y);

        // offset = 1 => insertion point = currentIndex + 1 = 1 (between A and B)
        f.player.addEventsDynamically(toInsert, 1);

        // expected final order: A, X, Y, B, C
        List<SaxEvent> expected = new ArrayList<>();
        expected.add(a);
        expected.add(x);
        expected.add(y);
        expected.add(b);
        expected.add(c);

        assertEquals(expected, f.eventList);
    }

    @Test
    public void addEventsDynamicallyWithNegativeOffsetWorks() {
        Fixture f = new Fixture();

        // initial list: [first, second]
        StartEvent first  = org.mockito.Mockito.mock(StartEvent.class);
        EndEvent   second = org.mockito.Mockito.mock(EndEvent.class);
        f.eventList.add(first);
        f.eventList.add(second);

        // set currentIndex to point after the first element (i.e., index 1)
        f.player.currentIndex = 1;

        // Insert before the element at index 1 using offset = -1
        BodyEvent extra = org.mockito.Mockito.mock(BodyEvent.class);
        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(extra);

        f.player.addEventsDynamically(toInsert, -1); // insertion index = 0

        // Expected order: extra, first, second
        List<SaxEvent> expected = new ArrayList<>();
        expected.add(extra);
        expected.add(first);
        expected.add(second);

        assertEquals(expected, f.eventList);
    }
}
