package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.InOrder;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EventPlayerTest {

    /** Helper to create a dummy Locator (mocked, because Locator is an interface). */
    private Locator mockLocator() {
        Locator loc = mock(Locator.class);
        when(loc.getLineNumber()).thenReturn(1);
        when(loc.getColumnNumber()).thenReturn(1);
        return loc;
    }

    /** Helper to create a simple StartEvent with minimal (null) data. */
    private StartEvent createStartEvent() {
        String ns = "";
        String local = "test";
        String qName = "test";
        Attributes attrs = new AttributesImpl(); // empty attributes
        Locator loc = mockLocator();
        ElementPath path = new ElementPath();
        return new StartEvent(ns, local, qName, attrs, loc, path);
    }

    /** Helper to create a simple BodyEvent with some text. */
    private BodyEvent createBodyEvent(String text) {
        Locator loc = mockLocator();
        return new BodyEvent(text, loc);
    }

    /** Helper to create a simple EndEvent. */
    private EndEvent createEndEvent() {
        String ns = "";
        String local = "test";
        String qName = "test";
        Locator loc = mockLocator();
        return new EndEvent(ns, local, qName, loc);
    }

    /** Creates a fully‑initialised SaxEventInterpreter that can be spied on. */
    private SaxEventInterpreter createInterpreter() {
        Context context = new Context();
        RuleStore ruleStore = new RuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyList = new ArrayList<>();
        return new SaxEventInterpreter(context, ruleStore, elementPath, emptyList);
    }

    @Test
    public void testGetCopyOfPlayerEventListReturnsIndependentCopy() {
        // Prepare original list with a single event
        List<SaxEvent> original = new ArrayList<>();
        StartEvent start = createStartEvent();
        original.add(start);

        // Build player
        EventPlayer player = new EventPlayer(createInterpreter(), original);

        // Obtain a copy and mutate it
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        assertThat(copy, hasSize(1));
        copy.add(createEndEvent());

        // Original list must stay unchanged
        assertThat(original, hasSize(1));
        assertSame(start, original.get(0));
    }

    @Test
    public void testPlayInvokesInterpreterMethodsInCorrectOrder() {
        // Build a sequence: Start, Body, End
        List<SaxEvent> events = new ArrayList<>();
        StartEvent start = createStartEvent();
        BodyEvent body = createBodyEvent("some text");
        EndEvent end = createEndEvent();
        events.add(start);
        events.add(body);
        events.add(end);

        // Spy on a real interpreter
        SaxEventInterpreter realInterpreter = createInterpreter();
        SaxEventInterpreter interpreterSpy = spy(realInterpreter);

        EventPlayer player = new EventPlayer(interpreterSpy, events);
        player.play();

        // Verify each method called exactly once with the proper argument
        InOrder inOrder = inOrder(interpreterSpy);
        inOrder.verify(interpreterSpy, times(1)).startElement(start);
        inOrder.verify(interpreterSpy, times(1)).characters(body);
        inOrder.verify(interpreterSpy, times(1)).endElement(end);

        // No other interactions
        verifyNoMoreInteractions(interpreterSpy);
    }

    @Test
    public void testAddEventsDynamicallyInsertsAtCorrectPosition() throws Exception {
        // Initial list: start, body, end
        List<SaxEvent> initial = new ArrayList<>();
        StartEvent start1 = createStartEvent();
        BodyEvent body1 = createBodyEvent("one");
        EndEvent end1 = createEndEvent();
        initial.add(start1);
        initial.add(body1);
        initial.add(end1);

        EventPlayer player = new EventPlayer(createInterpreter(), initial);

        // Simulate that play has already processed the first event
        // by setting currentIndex to 1 via reflection
        java.lang.reflect.Field idxField = EventPlayer.class.getDeclaredField("currentIndex");
        idxField.setAccessible(true);
        idxField.setInt(player, 1);

        // Events to insert dynamically
        List<SaxEvent> toInsert = new ArrayList<>();
        StartEvent start2 = createStartEvent(); // new start
        toInsert.add(start2);

        // Insert with offset 0 (i.e., right after currentIndex)
        player.addEventsDynamically(toInsert, 0);

        // Verify the internal list now contains the new event at index 1
        List<SaxEvent> after = player.getCopyOfPlayerEventList();
        assertThat(after, hasSize(4));
        assertSame(start1, after.get(0));
        assertSame(start2, after.get(1));
        assertSame(body1, after.get(2));
        assertSame(end1, after.get(3));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamicallyWithInvalidOffsetThrows() {
        List<SaxEvent> initial = new ArrayList<>();
        initial.add(createStartEvent());

        EventPlayer player = new EventPlayer(createInterpreter(), initial);

        // currentIndex is 0, offset -2 would produce a negative insertion index
        player.addEventsDynamically(new ArrayList<SaxEvent>() {{
            add(createEndEvent());
        }}, -2);
    }
}
