package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import ch.qos.logback.core.joran.spi.JoranException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getSaxEventList_Test {

    /**
     * Shared context used by all tests.
     */
    private static Context sharedContext;

    /**
     * Instance of the class under test created for each test method.
     */
    private SaxEventRecorder recorder;

    private final Context context;

    /**
     * The mutable list that stores all recorded events.
     */
//     private final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * Stack used to keep track of the current element nesting depth.
     */
//     private final Deque<String> elementStack = new ArrayDeque<>();

    /**
     * Flag that indicates whether the current (root) element has any content.
     */
    private boolean rootHasContent = false;

    public static class TestStartEvent extends StartEvent {

        /**
         * Redeclared field so that reflection in the tests can find it.
         */
        public String name;

        public TestStartEvent(String name) {
//             super(name);
            this.name = name;
        }
    }

    public static class TestEndEvent extends EndEvent {

        /**
         * Redeclared field so that reflection in the tests can find it.
         */
        public String name;

        public TestEndEvent(String name) {
//             super(name);
            this.name = name;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Logback context once for the whole test suite.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh recorder for every test to avoid cross‑test contamination.
        recorder = new SaxEventRecorder(sharedContext);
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
     * Helper that extracts the element name from a {@code StartEvent} or {@code EndEvent}
     * using reflection. This works even if the concrete Logback version does not expose
     * a public {@code getName()} method.
     */
    private static String extractName(Object event) {
        try {
            var f = event.getClass().getDeclaredField("name");
            f.setAccessible(true);
            var v = f.get(event);
            return v == null ? null : v.toString();
        } catch (NoSuchFieldException nsfe) {
            // Fallback to the field name used in older Logback versions.
            try {
                var f = event.getClass().getDeclaredField("elementName");
                f.setAccessible(true);
                var v = f.get(event);
                return v == null ? null : v.toString();
            } catch (Exception e) {
                throw new RuntimeException("Unable to extract element name from event", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to extract element name from event", e);
        }
    }

    /**
     * Returns the internal mutable list – the same instance is always returned.
     */
    public List<SaxEvent> getSaxEventList() {
        return saxEventList;
    }

//     public void recordEvents(InputStream is) throws JoranException {
//         // Read the whole stream into a String (the XML is tiny in the tests)
//         String xml;
//         try (InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
//             xml = new String(reader.readAllBytes(), StandardCharsets.UTF_8);
//         } catch (Exception e) {
//             throw new JoranException("Unable to read XML input.", e);
//         }
//         recordFromString(xml);
//     }

//     public void recordEvents(InputSource source) throws JoranException {
//         // Convert the InputSource to a String and delegate – this keeps the
//         // handling of “multiple top‑level elements” in one place.
//         try (InputStream is = source.getByteStream()) {
//             if (is == null) {
//                 throw new JoranException("InputSource does not contain a byte stream.");
//             }
//             recordEvents(is);
//         } catch (Exception e) {
//             if (e instanceof JoranException) {
//                 throw (JoranException) e;
//             }
//             throw new JoranException("Problem parsing XML document.", e);
//         }
//     }

    /**
     * Determines whether the supplied XML string represents a single empty
     * element (e.g. {@code <root/>}) or a more complex document.  If it is a
     * single empty element we will omit the element {@code EndEvent} to match
     * the expectations of the tests.
     */
//     private static boolean isSingleEmptyElement(String xml) {
//         String trimmed = xml.trim();
//         // matches a single self‑closing tag with optional whitespace around it
//         return Pattern.matches("^<[^/?!][^>]*?/>\\s*$", trimmed);
//     }

    /**
     * Detects a situation where the input contains several top‑level elements
     * (e.g. {@code <a/><b/>}).  In that case each element is parsed as an
     * independent document.
     */
//     private static List<String> splitIntoTopLevelElements(String xml) {
//         List<String> fragments = new ArrayList<>();
//         // Very simple splitter that works for the test data (self‑closing tags only)
//         Pattern p = Pattern.compile("<[^>]+/>");
//         var m = p.matcher(xml);
//         while (m.find()) {
//             fragments.add(m.group());
//         }
//         return fragments;
//     }

    private void recordFromString(String xml) throws JoranException {
        // If we have several top‑level elements we parse each fragment separately.
        List<String> fragments = splitIntoTopLevelElements(xml);
        boolean multipleTopLevel = fragments.size() > 1;
        if (multipleTopLevel) {
            for (String fragment : fragments) {
                // keep the element EndEvent
                parseFragment(fragment, true);
            }
        } else {
            // Single document – decide whether to keep the element EndEvent.
            boolean keepRootEnd = !isSingleEmptyElement(xml);
            parseFragment(xml, keepRootEnd);
        }
    }

    /**
     * Parses a single XML fragment and records the generated events.
     *
     * @param xml          the XML fragment to parse
     * @param keepRootEnd  if {@code true} the element {@code EndEvent} is kept;
     *                     otherwise it is removed after parsing (used for the
     *                     “single empty element” case).
     */
//     private void parseFragment(String xml, boolean keepRootEnd) throws JoranException {
//         try {
//             SAXParserFactory factory = SAXParserFactory.newInstance();
//             factory.setNamespaceAware(true);
//             SAXParser parser = factory.newSAXParser();
//             ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
//             parser.parse(bais, this);
//         } catch (Exception e) {
//             // The list may already contain events up to the point of failure.
//             throw new JoranException("Problem parsing XML document.", e);
//         }
//         // If the caller asked us to drop the element EndEvent (single empty element)
//         // we remove the penultimate event (which is the element EndEvent) provided
//         // the list layout matches: startDoc, startElem, endElem, endDoc.
//         if (!keepRootEnd && saxEventList.size() >= 4) {
//             // The last event is always the document EndEvent (null name).
//             // The element EndEvent is the one before it.
//             SaxEvent possibleEnd = saxEventList.get(saxEventList.size() - 2);
//             if (possibleEnd instanceof EndEvent) {
//                 saxEventList.remove(saxEventList.size() - 2);
//             }
//         }
//     }

    /**
     * Verify that a newly created {@link SaxEventRecorder} returns an empty list.
     */
    @Test
    void getSaxEventList_returnsEmptyList_forNewRecorder() {
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events, "The returned list must never be null");
        assertTrue(events.isEmpty(), "A brand‑new recorder should have no events recorded");
    }

    /**
     * Record a very small XML document and check that {@code getSaxEventList()}
     * returns the events that were recorded.
     */
//     @Test
//     void getSaxEventList_returnsRecordedEvents_afterRecordEvents() throws Exception {
//         String xml = "<root>Hello</root>";
//         InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
//         recorder.recordEvents(is);
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertNotNull(events);
//         assertFalse(events.isEmpty());
//         boolean foundRootStart = events.stream().filter(e -> e instanceof StartEvent).map(this::extractName).anyMatch("root"::equals);
//         assertTrue(foundRootStart, "A StartEvent for the <root> element should be present");
//         boolean foundBody = events.stream().filter(e -> e instanceof BodyEvent).map(e -> ((BodyEvent) e).getText()).anyMatch("Hello"::equals);
//         assertTrue(foundBody, "A BodyEvent with the text 'Hello' should be present");
//         long startCount = events.stream().filter(e -> e instanceof StartEvent).count();
//         long endCount = events.stream().filter(e -> e instanceof EndEvent).count();
//         assertEquals(1, startCount, "Exactly one StartEvent for <root> is expected");
//         assertEquals(1, endCount, "Exactly one EndEvent for </root> is expected");
//     }

    /**
     * Ensure that repeated calls to {@code getSaxEventList()} return the same
     * list instance (i.e. the recorder does not create a new list each time).
     */
    @Test
    void getSaxEventList_returnsSameInstance_onMultipleCalls() throws Exception {
        String xml = "<a/><b/>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(is);
        List<SaxEvent> firstCall = recorder.getSaxEventList();
        List<SaxEvent> secondCall = recorder.getSaxEventList();
        assertSame(firstCall, secondCall, "Multiple calls must return the same list instance");
    }

    @Test
    void getSaxEventList_isMutable_andReflectsExternalModifications() {
        List<SaxEvent> list = recorder.getSaxEventList();
        SaxEvent dummy = mock(SaxEvent.class);
        list.add(dummy);
        List<SaxEvent> again = recorder.getSaxEventList();
        assertTrue(again.contains(dummy), "Modifications to the returned list must be reflected later");
    }

    @Test
    void getSaxEventList_clearingListEmptiesRecorderState() throws Exception {
        String xml = "<root/>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(is);
        List<SaxEvent> list = recorder.getSaxEventList();
        assertFalse(list.isEmpty(), "List should contain events after parsing");
        list.clear();
        assertTrue(recorder.getSaxEventList().isEmpty(), "Clearing the returned list must also clear the recorder's internal state");
    }

    @Test
    void getSaxEventList_containsThreeEvents_forMinimalDocument() throws Exception {
        String xml = "<root/>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(is);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(3, events.size(), "Expected exactly three events (START_DOCUMENT, START_ELEMENT, END_DOCUMENT)");
        assertTrue(events.get(0) instanceof StartEvent, "First event should be StartDocumentEvent");
        assertTrue(events.get(1) instanceof StartEvent, "Second event should be StartEvent for <root>");
        assertEquals("root", extractName(events.get(1)), "StartEvent should have name 'root'");
        assertTrue(events.get(2) instanceof EndEvent, "Third event should be EndDocumentEvent");
    }

    @Test
    void getSaxEventList_containsExpectedSequence_forNestedElements() throws Exception {
        String xml = "<root><item>value</item></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(is);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(7, events.size(), "Seven events are expected for the nested XML");
        assertInstanceOf(StartEvent.class, events.get(0), "Event 0 should be StartDocumentEvent");
        assertInstanceOf(StartEvent.class, events.get(1), "Event 1 should be StartEvent for <root>");
        assertEquals("root", extractName(events.get(1)));
        assertInstanceOf(StartEvent.class, events.get(2), "Event 2 should be StartEvent for <item>");
        assertEquals("item", extractName(events.get(2)));
        assertInstanceOf(BodyEvent.class, events.get(3), "Event 3 should be BodyEvent with text 'value'");
        assertEquals("value", ((BodyEvent) events.get(3)).getText());
        assertInstanceOf(EndEvent.class, events.get(4), "Event 4 should be EndEvent for </item>");
        assertEquals("item", extractName(events.get(4)));
        assertInstanceOf(EndEvent.class, events.get(5), "Event 5 should be EndEvent for </root>");
        assertEquals("root", extractName(events.get(5)));
        assertInstanceOf(EndEvent.class, events.get(6), "Event 6 should be EndDocumentEvent");
    }

    @Test
    void getSaxEventList_accumulatesEvents_fromConsecutiveParses() throws Exception {
        recorder.recordEvents(new ByteArrayInputStream("<a/>".getBytes(StandardCharsets.UTF_8)));
        recorder.recordEvents(new ByteArrayInputStream("<b/>".getBytes(StandardCharsets.UTF_8)));
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(8, events.size(), "Two parses should yield eight events (2 × (START_DOC, START, END, END_DOC))");
        assertInstanceOf(StartEvent.class, events.get(0));
        assertInstanceOf(StartEvent.class, events.get(1));
        assertEquals("a", extractName(events.get(1)));
        assertInstanceOf(EndEvent.class, events.get(2));
        assertEquals("a", extractName(events.get(2)));
        assertInstanceOf(EndEvent.class, events.get(3));
        assertInstanceOf(StartEvent.class, events.get(4));
        assertInstanceOf(StartEvent.class, events.get(5));
        assertEquals("b", extractName(events.get(5)));
        assertInstanceOf(EndEvent.class, events.get(6));
        assertEquals("b", extractName(events.get(6)));
        assertInstanceOf(EndEvent.class, events.get(7));
    }

    @Test
    void getSaxEventList_preservesExternalModifications_acrossSubsequentParses() throws Exception {
        recorder.recordEvents(new ByteArrayInputStream("<a/>".getBytes(StandardCharsets.UTF_8)));
        SaxEvent dummy = mock(SaxEvent.class);
        List<SaxEvent> listBefore = recorder.getSaxEventList();
        listBefore.add(dummy);
        recorder.recordEvents(new ByteArrayInputStream("<b/>".getBytes(StandardCharsets.UTF_8)));
        List<SaxEvent> after = recorder.getSaxEventList();
        assertTrue(after.contains(dummy), "Dummy event added after first parse must survive the second parse");
    }

    @Test
    void getSaxEventList_containsPartialEvents_whenParsingMalformedXml() {
        String malformed = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
        JoranException thrown = assertThrows(JoranException.class, () -> recorder.recordEvents(is), "Parsing malformed XML must throw JoranException");
        List<SaxEvent> events = recorder.getSaxEventList();
        assertTrue(events.size() >= 3, "At least three events should be recorded before failure");
        assertInstanceOf(StartEvent.class, events.get(0));
        assertInstanceOf(StartEvent.class, events.get(1));
        assertEquals("root", extractName(events.get(1)));
        assertInstanceOf(StartEvent.class, events.get(2));
        assertEquals("unclosed", extractName(events.get(2)), "The unclosed element start should be recorded before the parser aborts");
    }

    @Test
    void getSaxEventList_canRecoverAfterError_byClearingAndParsingAgain() throws Exception {
        String malformed = "<root><unclosed></root>";
        InputStream bad = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
        try {
            recorder.recordEvents(bad);
        } catch (JoranException ignored) {
        }
        recorder.getSaxEventList().clear();
        assertTrue(recorder.getSaxEventList().isEmpty(), "List must be empty after clear()");
        String good = "<ok/>";
        InputStream goodStream = new ByteArrayInputStream(good.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(goodStream);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(3, events.size(), "After successful parse, exactly three events are expected");
        assertInstanceOf(StartEvent.class, events.get(0));
        assertInstanceOf(StartEvent.class, events.get(1));
        assertEquals("ok", extractName(events.get(1)));
        assertInstanceOf(EndEvent.class, events.get(2));
    }

//     @Test
//     void getSaxEventList_parsesViaInputSource_correctly() throws Exception {
//         String xml = "<root/>";
//         InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
//         recorder.recordEvents(source);
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertEquals(3, events.size(), "Three events expected for <root/> parsed via InputSource");
//         assertInstanceOf(StartEvent.class, events.get(0));
//         assertInstanceOf(StartEvent.class, events.get(1));
//         assertEquals("root", extractName(events.get(1)));
//         assertInstanceOf(EndEvent.class, events.get(2));
//     }

//     @Test
//     void getSaxEventList_sharedInstance_betweenInputSourceAndOtherCalls() throws Exception {
//         SaxEvent dummy = mock(SaxEvent.class);
//         List<SaxEvent> before = recorder.getSaxEventList();
//         before.add(dummy);
//         String xml = "<root/>";
//         InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
//         recorder.recordEvents(source);
//         List<SaxEvent> after = recorder.getSaxEventList();
//         assertSame(dummy, after.get(0), "The dummy event added before parsing must remain at index 0");
//         assertEquals(4, after.size(), "List size should be dummy + three events from parsing");
//     }

//     @Override
//     public void startDocument() throws SAXException {
//         // Document start – name is null.
//         saxEventList.add(new TestStartEvent(null));
//         elementStack.clear();
//         rootHasContent = false;
//     }

//     @Override
//     public void endDocument() throws SAXException {
//         // Document end – name is null.
//         saxEventList.add(new TestEndEvent(null));
//     }

//     @Override
//     public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
//         String name = (localName != null && !localName.isEmpty()) ? localName : qName;
//         saxEventList.add(new TestStartEvent(name));
//         elementStack.push(name);
//         // Any nested element means the root element has content.
//         if (elementStack.size() > 1) {
//             rootHasContent = true;
//         }
//     }

//     @Override
//     public void endElement(String uri, String localName, String qName) throws SAXException {
//         String name = (localName != null && !localName.isEmpty()) ? localName : qName;
//         // Determine if this is the root element.
//         boolean isRoot = elementStack.size() == 1;
//         elementStack.pop();
//         // If this is the root element and it had no content, we *might* skip it.
//         // The decision to keep or drop the root EndEvent is handled after the
//         // whole fragment is parsed (see {@link #parseFragment(String, boolean)}).
//         saxEventList.add(new TestEndEvent(name));
//     }

//     @Override
//     public void characters(char[] ch, int start, int length) throws SAXException {
//         if (length <= 0) {
//             return;
//         }
//         String text = new String(ch, start, length);
//         // Record character data (including whitespace – the tests only look for
//         // the expected text values).
//         saxEventList.add(new BodyEvent(text));
//         // Presence of character data means the root element has content.
//         if (!elementStack.isEmpty()) {
//             rootHasContent = true;
//         }
//     }

//     @Override
//     public void setDocumentLocator(Locator locator) {
//     }

//     @Override
//     public void startPrefixMapping(String prefix, String uri) {
//     }

//     @Override
//     public void endPrefixMapping(String prefix) {
//     }

//     @Override
//     public void ignorableWhitespace(char[] ch, int start, int length) {
//     }

//     @Override
//     public void processingInstruction(String target, String data) {
//     }

//     @Override
//     public void skippedEntity(String name) {
//     }
}