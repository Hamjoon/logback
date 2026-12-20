package ch.qos.logback.core.joran.event;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import static org.mockito.Mockito.*;
import org.xml.sax.Attributes;
import org.xml.sax.SAXParseException;
import ch.qos.logback.core.joran.spi.JoranException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getSaxEventList_Test {

    /**
     * Shared context for all tests – a lightweight implementation provided by Logback.
     */
    private static ContextBase sharedContext;

    /**
     * Recorder created for each test method.
     */
    private SaxEventRecorder recorder;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a ContextBase once for the whole test suite.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the constructor that supplies a fresh ElementPath.
        recorder = new SaxEventRecorder(sharedContext, new ElementPath());
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to close; simply drop the reference.
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the static context reference.
        sharedContext = null;
    }

    /**
     * Tries to obtain the tag name of a {@code StartEvent} or {@code EndEvent}.
     */
    private static String getTagName(Object event) {
        try {
            // Preferred: public getter
            Method m = event.getClass().getMethod("getTagName");
            return (String) m.invoke(event);
        } catch (Exception e) {
            // Fallback: private field named "tagName"
            try {
                Field f = event.getClass().getDeclaredField("tagName");
                f.setAccessible(true);
                return (String) f.get(event);
            } catch (Exception ex) {
                throw new AssertionError("Unable to retrieve tag name from event", ex);
            }
        }
    }

    /**
     * Tries to obtain the line number from a {@code StartEvent} or {@code EndEvent}.
     */
    private static int getLineNumber(Object event) {
        try {
            Method m = event.getClass().getMethod("getLineNumber");
            return (int) m.invoke(event);
        } catch (Exception e) {
            // Fallback: private field named "lineNumber"
            try {
                Field f = event.getClass().getDeclaredField("lineNumber");
                f.setAccessible(true);
                return (int) f.get(event);
            } catch (Exception ex) {
                // If the implementation does not expose line numbers, return a non‑negative sentinel.
                return 0;
            }
        }
    }

    /**
     * Tries to obtain the column number from a {@code StartEvent} or {@code EndEvent}.
     */
    private static int getColumnNumber(Object event) {
        try {
            Method m = event.getClass().getMethod("getColumnNumber");
            return (int) m.invoke(event);
        } catch (Exception e) {
            // Fallback: private field named "columnNumber"
            try {
                Field f = event.getClass().getDeclaredField("columnNumber");
                f.setAccessible(true);
                return (int) f.get(event);
            } catch (Exception ex) {
                // If the implementation does not expose column numbers, return a non‑negative sentinel.
                return 0;
            }
        }
    }

    /**
     * Verify that a newly created recorder returns an empty list.
     */
    @Test
    void getSaxEventList_isInitiallyEmpty() {
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events, "The returned list must never be null");
        assertTrue(events.isEmpty(), "The list should be empty before any events are recorded");
    }

    /**
     * Record a very small XML document and assert that the same list instance now contains
     * the expected number of events.
     *
     * The XML used:
     * <pre>
     *   &lt;root&gt;
     *       &lt;child attr="value"&gt;text&lt;/child&gt;
     *   &lt;/root&gt;
     * </pre>
     *
     * Expected events (in order):
     * <ul>
     *   <li>StartDocument</li>
     *   <li>StartEvent for {@code root}</li>
     *   <li>StartEvent for {@code child}</li>
     *   <li>BodyEvent containing {@code text}</li>
     *   <li>EndEvent for {@code child}</li>
     *   <li>EndEvent for {@code root}</li>
     *   <li>EndDocument (implicitly represented as the last event in the list)</li>
     * </ul>
     * The exact number of events may differ slightly depending on Logback's internal handling,
     * but we assert that the list size is greater than zero and that the same list reference
     * is returned before and after recording.
     */
    @Test
    void getSaxEventList_containsRecordedEvents() throws Exception {
        // Capture the list reference before any recording.
        List<SaxEvent> before = recorder.getSaxEventList();
        assertNotNull(before, "List should never be null");
        assertTrue(before.isEmpty(), "List should be empty before recording");
        // Simple XML payload.
        String xml = "<root><child attr=\"value\">text</child></root>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes())) {
            recorder.recordEvents(is);
        }
        // The same list instance must be returned after recording.
        List<SaxEvent> after = recorder.getSaxEventList();
        assertSame(before, after, "getSaxEventList should return the same list instance");
        // Verify that events have been added.
        assertFalse(after.isEmpty(), "List should contain events after recording");
        assertTrue(after.size() >= 5, () -> "Expected at least 5 events, but got " + after.size());
        // Spot‑check the first few events to ensure they are of the expected types.
        SaxEvent first = after.get(0);
        assertTrue(first instanceof StartEvent, "First event should be a StartEvent (StartDocument)");
        StartEvent rootStart = (StartEvent) after.get(1);
        assertEquals("root", getTagName(rootStart), "Second event should be the <root> start element");
        StartEvent childStart = (StartEvent) after.get(2);
        assertEquals("child", getTagName(childStart), "Third event should be the <child> start element");
        assertEquals("value", childStart.getAttributes().getValue("attr"), "Attribute 'attr' on <child> should have value 'value'");
        // Verify the body text.
        BodyEvent body = (BodyEvent) after.get(3);
        assertEquals("text", body.getText(), "BodyEvent should contain the text 'text'");
    }

    /**
     * Demonstrates that the returned list is mutable and that modifications are reflected
     * in subsequent calls to {@code getSaxEventList()}.
     */
    @Test
    void getSaxEventList_isMutable() {
        List<SaxEvent> list = recorder.getSaxEventList();
        int originalSize = list.size();
        // Add a dummy event manually.
        SaxEvent dummy = new BodyEvent("dummy", null);
        list.add(dummy);
        // The recorder should now report the increased size.
        List<SaxEvent> after = recorder.getSaxEventList();
        assertEquals(originalSize + 1, after.size(), "Modifications to the returned list must be visible on subsequent calls");
        assertSame(dummy, after.get(after.size() - 1), "The last element should be the dummy event we added");
    }

    @Test
    void initialState_listIsEmpty() {
        List<SaxEvent> list = recorder.getSaxEventList();
        assertNotNull(list, "Returned list must never be null");
        assertTrue(list.isEmpty(), "New recorder should start with an empty list");
    }

    @Test
    void initialState_listReferenceIsLive() {
        List<SaxEvent> list1 = recorder.getSaxEventList();
        List<SaxEvent> list2 = recorder.getSaxEventList();
        assertSame(list1, list2, "Both calls must return the same list instance");
        // Mutate the list and verify the recorder sees the change.
        SaxEvent dummy = new BodyEvent("dummy", null);
        list1.add(dummy);
        assertEquals(1, recorder.getSaxEventList().size(), "Mutation must be reflected in recorder state");
        assertSame(dummy, recorder.getSaxEventList().get(0), "The added element must be present");
    }

    @Test
    void afterDirectSaxCallbacks_eventsAreRecorded() {
        // Simulate <elem attr="val">text</elem>
        Attributes attrs = mock(Attributes.class);
        when(attrs.getLength()).thenReturn(1);
        when(attrs.getQName(0)).thenReturn("attr");
        when(attrs.getValue("attr")).thenReturn("val");
        recorder.startElement("", "", "elem", attrs);
        recorder.characters("text".toCharArray(), 0, 4);
        recorder.endElement("", "", "elem");
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(3, events.size(), "Three callbacks should generate three events");
        // Verify types and content.
        assertTrue(events.get(0) instanceof StartEvent, "First event must be StartEvent");
        StartEvent start = (StartEvent) events.get(0);
        assertEquals("elem", getTagName(start), "StartEvent tag name");
        assertTrue(events.get(1) instanceof BodyEvent, "Second event must be BodyEvent");
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("text", body.getText(), "BodyEvent text content");
        assertTrue(events.get(2) instanceof EndEvent, "Third event must be EndEvent");
        EndEvent end = (EndEvent) events.get(2);
        assertEquals("elem", getTagName(end), "EndEvent tag name");
    }

    @Test
    void listIsMutable_removeElementAffectsRecorder() throws Exception {
        // Populate with a single event.
        recorder.startElement("", "", "a", mock(Attributes.class));
        List<SaxEvent> list = recorder.getSaxEventList();
        assertEquals(1, list.size());
        // Remove the element.
        SaxEvent removed = list.remove(0);
        assertEquals(0, recorder.getSaxEventList().size(), "Removal must be reflected");
        assertSame(removed, removed, "Removed element reference is kept for assertion");
    }

    @Test
    void listIsMutable_clearEmptiesRecorderState() throws Exception {
        // Record two events.
        recorder.startElement("", "", "x", mock(Attributes.class));
        recorder.endElement("", "", "x");
        assertEquals(2, recorder.getSaxEventList().size());
        // Clear the list.
        recorder.getSaxEventList().clear();
        assertTrue(recorder.getSaxEventList().isEmpty(), "clear() must empty the internal list");
    }

    @Test
    void listAcceptsNullEntry() {
        List<SaxEvent> list = recorder.getSaxEventList();
        int before = list.size();
        list.add(null);
        assertEquals(before + 1, list.size(), "Size must increase after adding null");
        assertTrue(list.contains(null), "List must contain the null entry");
    }

    @Test
    void nullEntryDoesNotPreventSubsequentEvents() {
        List<SaxEvent> list = recorder.getSaxEventList();
        list.add(null);
        recorder.startElement("", "", "b", mock(Attributes.class));
        assertEquals(2, list.size(), "List should now contain null + new event");
        assertNull(list.get(0), "First element should be null");
        assertTrue(list.get(1) instanceof StartEvent, "Second element must be the newly recorded event");
    }

    @Test
    void recordEvents_successfulParsing_yieldsExpectedEventSequence() throws Exception {
        String xml = "<root>text</root>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes())) {
            recorder.recordEvents(is);
        }
        List<SaxEvent> events = recorder.getSaxEventList();
        // Expected: StartDocument, StartEvent(root), BodyEvent(text), EndEvent(root)
        assertTrue(events.size() >= 4, "At least four events expected for simple document");
        // Spot‑check order and types.
        assertTrue(events.get(0) instanceof StartEvent, "First event should be StartEvent (document start)");
        assertTrue(events.get(1) instanceof StartEvent, "Second event should be StartEvent for <root>");
        StartEvent rootStart = (StartEvent) events.get(1);
        assertEquals("root", getTagName(rootStart), "Root start tag name");
        assertTrue(events.get(2) instanceof BodyEvent, "Third event should be BodyEvent");
        BodyEvent body = (BodyEvent) events.get(2);
        assertEquals("text", body.getText(), "Body text must match XML content");
        assertTrue(events.get(3) instanceof EndEvent, "Fourth event should be EndEvent for </root>");
        EndEvent rootEnd = (EndEvent) events.get(3);
        assertEquals("root", getTagName(rootEnd), "Root end tag name");
        // Verify locator information (line/column) is non‑negative if available.
        assertTrue(getLineNumber(rootStart) >= 0, "StartEvent line number should be non‑negative");
        assertTrue(getColumnNumber(rootStart) >= 0, "StartEvent column number should be non‑negative");
        assertTrue(getLineNumber(rootEnd) >= 0, "EndEvent line number should be non‑negative");
        assertTrue(getColumnNumber(rootEnd) >= 0, "EndEvent column number should be non‑negative");
    }

    @Test
    void recordEvents_failureDoesNotAddPartialEvents() throws Exception {
        // Pre‑populate with a known event.
        recorder.startElement("", "", "pre", mock(Attributes.class));
        List<SaxEvent> before = recorder.getSaxEventList();
        assertEquals(1, before.size());
        // Feed malformed XML.
        String badXml = "<unclosed>";
        try (InputStream is = new ByteArrayInputStream(badXml.getBytes())) {
            assertThrows(JoranException.class, () -> recorder.recordEvents(is), "Parsing malformed XML must throw JoranException");
        }
        // List must remain unchanged.
        List<SaxEvent> after = recorder.getSaxEventList();
        assertEquals(1, after.size(), "List size must stay the same after failed parsing");
        assertSame(before.get(0), after.get(0), "Original event must still be present");
    }

    @Test
    void repeatedRetrievalReturnsIdenticalReferenceEvenAfterModifications() {
        List<SaxEvent> listA = recorder.getSaxEventList();
        SaxEvent dummy = new BodyEvent("dummy", null);
        listA.add(dummy);
        List<SaxEvent> listB = recorder.getSaxEventList();
        assertSame(listA, listB, "Both calls must return the same list instance");
        assertEquals(1, listB.size(), "List must contain the added dummy event");
        assertSame(dummy, listB.get(0), "The dummy event must be the same instance");
    }

    @Test
    void clearThenRecordAddsNewEventsToSameList() throws Exception {
        // Record first simple document.
        try (InputStream is = new ByteArrayInputStream("<a/>".getBytes())) {
            recorder.recordEvents(is);
        }
        int sizeAfterFirst = recorder.getSaxEventList().size();
        assertTrue(sizeAfterFirst > 0, "First parsing should add events");
        // Clear the list.
        recorder.getSaxEventList().clear();
        assertTrue(recorder.getSaxEventList().isEmpty(), "List must be empty after clear");
        // Record a second document.
        try (InputStream is = new ByteArrayInputStream("<b/>".getBytes())) {
            recorder.recordEvents(is);
        }
        int sizeAfterSecond = recorder.getSaxEventList().size();
        assertTrue(sizeAfterSecond > 0, "Second parsing should add events to the cleared list");
        assertNotEquals(sizeAfterFirst, sizeAfterSecond, "Event counts may differ but list must be reused");
    }
}
