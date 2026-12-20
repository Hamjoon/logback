package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.ElementPath;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SBTest {

    /**
     * Minimal stub implementation of {@link SaxEventInterpreter} required for the
     * {@link EventPlayer} constructor. The {@code interpret} method does nothing
     * because the test only verifies list handling, not event interpretation.
     */
    private static final SaxEventInterpreter DUMMY_INTERPRETER = new SaxEventInterpreter() {
        @Override
        public void interpret(SaxEvent event) {
            // no‑op
        }
    };

    @Test
    public void testGetCopyOfPlayerEventList() {
        // -----------------------------------------------------------------
        // Arrange – create an EventPlayer with a pre‑populated list of events
        // -----------------------------------------------------------------
        List<SaxEvent> internalList = new ArrayList<>();

        // Build the required event objects using the constructors that the
        // Logback library provides.
        ElementPath elementPath = new ElementPath();               // simple, empty path
        StartEvent start = new StartEvent(
                elementPath,
                "root",          // element name
                null,            // namespace URI
                null,            // qName
                new AttributesImpl(),
                null);           // locator (can be null for the test)

        BodyEvent body = new BodyEvent(
                "some text",    // body text
                null);          // locator

        EndEvent end = new EndEvent(
                "root",         // element name
                null,           // namespace URI
                null,           // qName
                null);          // locator

        // Populate the internal list that will be handed to EventPlayer.
        internalList.add(start);
        internalList.add(body);
        internalList.add(end);

        // Construct the EventPlayer with the dummy interpreter and the list.
        EventPlayer player = new EventPlayer(DUMMY_INTERPRETER, internalList);

        // ---------------------------------------------------------------
        // Act – obtain a copy of the internal event list from the player
        // ---------------------------------------------------------------
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // ---------------------------------------------------------------
        // Assert – the copy contains the same elements in the same order
        // ---------------------------------------------------------------
        assertEquals("Copy should contain three events", 3, copy.size());
        assertSame("First element should be the same object added", start, copy.get(0));
        assertSame("Second element should be the same object added", body, copy.get(1));
        assertSame("Third element should be the same object added", end, copy.get(2));

        // ---------------------------------------------------------------
        // Assert – the returned list is a new list, not the internal list
        // ---------------------------------------------------------------
        assertNotSame("Returned list must be a new instance", copy, player.getCopyOfPlayerEventList());

        // ---------------------------------------------------------------
        // Modify the copy and verify that the original list inside EventPlayer is unchanged
        // ---------------------------------------------------------------
        copy.remove(0);
        List<SaxEvent> afterModification = player.getCopyOfPlayerEventList();
        assertEquals("Original list inside EventPlayer must remain unchanged after modifying the copy",
                3, afterModification.size());
        assertSame("First element of original list must still be the start event",
                start, afterModification.get(0));
    }
}
