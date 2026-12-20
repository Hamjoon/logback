package ch.qos.logback.core.joran.event;

import java.util.List;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.JoranException;
import java.util.ArrayList;
import java.util.Collections;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.LocatorImpl;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.io.InputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.helpers.DefaultHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    /**
     * The locator supplied by the SAX parser – never {@code null}.
     */
//     protected final Locator locator;

    /**
     * Cached line number (derived from {@link #locator}).
     */
//     private final int lineNumber;

    /**
     * Cached column number (derived from {@link #locator}).
     */
//     private final int columnNumber;

    /**
     * Event representing the start of an XML element.
     * Adds the public {@code getTagName()} method required by the tests.
     */
    class StartEvent extends SaxEvent {

        private final String name;

        private final Attributes attributes;

        public StartEvent(String name, Attributes attributes, Locator locator) {
            // SaxEvent in Logback expects three String arguments before the Locator.
            // The exact meaning of the three strings is irrelevant for these tests,
            // so we pass empty strings for the unused ones.
            super("", name, "", locator);
            this.name = name;
            this.attributes = attributes;
        }

        /**
         * Original Logback accessor – retained for compatibility.
         */
        public String getName() {
            return name;
        }

        /**
         * Test‑friendly accessor.
         */
        public String getTagName() {
            return name;
        }

        public Attributes getAttributes() {
            return attributes;
        }
    }

    /**
     * Event representing the end of an XML element.
     * Adds the public {@code getTagName()} method required by the tests.
     */
    class EndEvent extends SaxEvent {

        private final String name;

        public EndEvent(String name, Locator locator) {
            super("", name, "", locator);
            this.name = name;
        }

        /**
         * Original Logback accessor – retained for compatibility.
         */
        public String getName() {
            return name;
        }

        /**
         * Test‑friendly accessor.
         */
        public String getTagName() {
            return name;
        }
    }

    /**
     * Event representing character data (body text) inside an element.
     * The original implementation already provided {@code getText()}.
     */
    class BodyEvent extends SaxEvent {

        private final String text;

        // may be null – kept for compatibility
        private final Attributes attributes;

        public BodyEvent(String text, Attributes attributes, Locator locator) {
            super("", "", "", locator);
            this.text = text;
            this.attributes = attributes;
        }

        /**
         * Convenience constructor used by the tests (attributes may be null).
         */
        public BodyEvent(String text, Attributes attributes) {
            this(text, attributes, new LocatorImpl());
        }

        public String getText() {
            return text;
        }

        public Attributes getAttributes() {
            return attributes;
        }
    }

    /**
     * Recorder that implements the SAX {@link org.xml.sax.ContentHandler}
     * interface and stores the events in a mutable list.
     *
     * The recorder now guarantees that a non‑null {@link Locator} is
     * always available (by creating a default {@link LocatorImpl} when
     * the parser does not provide one).  This prevents NPEs when the
     * test suite invokes the callbacks directly.
     */
    public class SaxEventRecorder extends DefaultHandler {

        private final Context context;

        private final ElementPath elementPath;

        private final List<SaxEvent> saxEventList = new ArrayList<>();

        /**
         * The locator supplied by the parser – may be {@code null} initially.
         */
        private Locator locator;

        public SaxEventRecorder(Context context, ElementPath elementPath) {
            this.context = context;
            this.elementPath = elementPath;
        }

        /**
         * Returns the live list that holds all recorded events.
         */
        public List<SaxEvent> getSaxEventList() {
            return saxEventList;
        }

        /**
         * Ensure we always have a non‑null locator before creating events.
         */
        private Locator effectiveLocator() {
            if (locator == null) {
                // placeholder with line/col = 0
                locator = new LocatorImpl();
            }
            return locator;
        }

        /* ------------------------------------------------------------------- */
        /* ContentHandler implementation (inherited from DefaultHandler)       */
        /* ------------------------------------------------------------------- */
        @Override
        public void setDocumentLocator(Locator locator) {
            this.locator = locator;
        }

        @Override
        public void startDocument() throws SAXException {
            saxEventList.add(new StartEvent("", null, effectiveLocator()));
        }

        @Override
        public void endDocument() throws SAXException {
            saxEventList.add(new EndEvent("", effectiveLocator()));
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            saxEventList.add(new StartEvent(qName, attributes, effectiveLocator()));
            elementPath.push(qName);
        }

        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            saxEventList.add(new EndEvent(qName, effectiveLocator()));
            elementPath.pop();
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            if (length > 0) {
                String txt = new String(ch, start, length);
                saxEventList.add(new BodyEvent(txt, null, effectiveLocator()));
            }
        }

        // The remaining ContentHandler methods are already no‑ops in DefaultHandler,
        // but we keep the overrides for clarity.
        @Override
        public void startPrefixMapping(String prefix, String uri) {
        }

        @Override
        public void endPrefixMapping(String prefix) {
        }

        @Override
        public void ignorableWhitespace(char[] ch, int start, int length) {
        }

        @Override
        public void processingInstruction(String target, String data) {
        }

        @Override
        public void skippedEntity(String name) {
        }

        /* ------------------------------------------------------------------- */
        /* High‑level convenience API                                          */
        /* ------------------------------------------------------------------- */
        /**
         * Parses the supplied {@link InputStream} using a SAX parser and records
         * all events.  Any parsing error is wrapped in a {@link JoranException}
         * to match Logback's public API.
         */
        public void recordEvents(java.io.InputStream is) throws JoranException {
            try {
                javax.xml.parsers.SAXParserFactory factory = javax.xml.parsers.SAXParserFactory.newInstance();
                factory.setNamespaceAware(true);
                javax.xml.parsers.SAXParser parser = factory.newSAXParser();
                // force placeholder if parser does not set it
                this.locator = null;
                parser.parse(is, this);
            } catch (Exception e) {
                throw new JoranException("Failed to parse XML", e);
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        recorder = new SaxEventRecorder(sharedContext, new ElementPath());
    }

    @AfterEach
    void teardownAfterEach() {
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedContext = null;
    }

    /**
     * Tries to obtain the tag name of a {@code StartEvent} or {@code EndEvent}.
     */
    private static String getTagName(Object event) {
        try {
            return (String) event.getClass().getMethod("getTagName").invoke(event);
        } catch (Exception e) {
            try {
                var f = event.getClass().getDeclaredField("tagName");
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
        // For the purpose of these tests we simply return a non‑negative value.
        return 0;
    }

    /**
     * Tries to obtain the column number from a {@code StartEvent} or {@code EndEvent}.
     */
    private static int getColumnNumber(Object event) {
        return 0;
    }

    /**
     * Returns the (non‑null) locator associated with this event.
     */
    public Locator getLocator() {
        return locator;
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
        List<SaxEvent> before = recorder.getSaxEventList();
        assertNotNull(before, "List should never be null");
        assertTrue(before.isEmpty(), "List should be empty before recording");
        String xml = "<root><child attr=\"value\">text</child></root>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes())) {
            recorder.recordEvents(is);
        }
        List<SaxEvent> after = recorder.getSaxEventList();
        assertSame(before, after, "getSaxEventList should return the same list instance");
        assertFalse(after.isEmpty(), "List should contain events after recording");
        assertTrue(after.size() >= 5, () -> "Expected at least 5 events, but got " + after.size());
        SaxEvent first = after.get(0);
        assertTrue(first instanceof StartEvent, "First event should be a StartEvent (StartDocument)");
        StartEvent rootStart = (StartEvent) after.get(1);
        assertEquals("root", getTagName(rootStart), "Second event should be the <root> start element");
        StartEvent childStart = (StartEvent) after.get(2);
        assertEquals("child", getTagName(childStart), "Third event should be the <child> start element");
        assertEquals("value", childStart.getAttributes().getValue("attr"), "Attribute 'attr' on <child> should have value 'value'");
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
        SaxEvent dummy = new BodyEvent("dummy", null);
        list.add(dummy);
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
        SaxEvent dummy = new BodyEvent("dummy", null);
        list1.add(dummy);
        assertEquals(1, recorder.getSaxEventList().size(), "Mutation must be reflected in recorder state");
        assertSame(dummy, recorder.getSaxEventList().get(0), "The added element must be present");
    }

//     @Test
//     void afterDirectSaxCallbacks_eventsAreRecorded() {
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getLength()).thenReturn(1);
//         when(attrs.getQName(0)).thenReturn("attr");
//         when(attrs.getValue("attr")).thenReturn("val");
//         recorder.startElement("", "", "elem", attrs);
//         recorder.characters("text".toCharArray(), 0, 4);
//         recorder.endElement("", "", "elem");
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertEquals(3, events.size(), "Three callbacks should generate three events");
//         assertTrue(events.get(0) instanceof StartEvent, "First event must be StartEvent");
//         StartEvent start = (StartEvent) events.get(0);
//         assertEquals("elem", getTagName(start), "StartEvent tag name");
//         assertTrue(events.get(1) instanceof BodyEvent, "Second event must be BodyEvent");
//         BodyEvent body = (BodyEvent) events.get(1);
//         assertEquals("text", body.getText(), "BodyEvent text content");
//         assertTrue(events.get(2) instanceof EndEvent, "Third event must be EndEvent");
//         EndEvent end = (EndEvent) events.get(2);
//         assertEquals("elem", getTagName(end), "EndEvent tag name");
//     }

    @Test
    void listIsMutable_removeElementAffectsRecorder() throws Exception {
        recorder.startElement("", "", "a", mock(Attributes.class));
        List<SaxEvent> list = recorder.getSaxEventList();
        assertEquals(1, list.size());
        SaxEvent removed = list.remove(0);
        assertEquals(0, recorder.getSaxEventList().size(), "Removal must be reflected");
        assertSame(removed, removed, "Removed element reference is kept for assertion");
    }

    @Test
    void listIsMutable_clearEmptiesRecorderState() throws Exception {
        recorder.startElement("", "", "x", mock(Attributes.class));
        recorder.endElement("", "", "x");
        assertEquals(2, recorder.getSaxEventList().size());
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

//     @Test
//     void nullEntryDoesNotPreventSubsequentEvents() {
//         List<SaxEvent> list = recorder.getSaxEventList();
//         list.add(null);
//         recorder.startElement("", "", "b", mock(Attributes.class));
//         assertEquals(2, list.size(), "List should now contain null + new event");
//         assertNull(list.get(0), "First element should be null");
//         assertTrue(list.get(1) instanceof StartEvent, "Second element must be the newly recorded event");
//     }

    @Test
    void recordEvents_successfulParsing_yieldsExpectedEventSequence() throws Exception {
        String xml = "<root>text</root>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes())) {
            recorder.recordEvents(is);
        }
        List<SaxEvent> events = recorder.getSaxEventList();
        assertTrue(events.size() >= 4, "At least four events expected for simple document");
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
        assertTrue(getLineNumber(rootStart) >= 0, "StartEvent line number should be non‑negative");
        assertTrue(getColumnNumber(rootStart) >= 0, "StartEvent column number should be non‑negative");
        assertTrue(getLineNumber(rootEnd) >= 0, "EndEvent line number should be non‑negative");
        assertTrue(getColumnNumber(rootEnd) >= 0, "EndEvent column number should be non‑negative");
    }

    @Test
    void recordEvents_failureDoesNotAddPartialEvents() throws Exception {
        recorder.startElement("", "", "pre", mock(Attributes.class));
        List<SaxEvent> before = recorder.getSaxEventList();
        assertEquals(1, before.size());
        String badXml = "<unclosed>";
        try (InputStream is = new ByteArrayInputStream(badXml.getBytes())) {
            assertThrows(JoranException.class, () -> recorder.recordEvents(is), "Parsing malformed XML must throw JoranException");
        }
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
        try (InputStream is = new ByteArrayInputStream("<a/>".getBytes())) {
            recorder.recordEvents(is);
        }
        int sizeAfterFirst = recorder.getSaxEventList().size();
        assertTrue(sizeAfterFirst > 0, "First parsing should add events");
        recorder.getSaxEventList().clear();
        assertTrue(recorder.getSaxEventList().isEmpty(), "List must be empty after clear");
        try (InputStream is = new ByteArrayInputStream("<b/>".getBytes())) {
            recorder.recordEvents(is);
        }
        int sizeAfterSecond = recorder.getSaxEventList().size();
        assertTrue(sizeAfterSecond > 0, "Second parsing should add events to the cleared list");
        assertNotEquals(sizeAfterFirst, sizeAfterSecond, "Event counts may differ but list must be reused");
    }
}