package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.JoranException;
import org.mockito.Mock;
import org.xml.sax.InputSource;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;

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
        // Explicitly drop the reference – helps the GC and makes the intent clear.
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
        sharedContext = null;
    }

    /**
     * Helper that extracts the element name from a {@code StartEvent} or {@code EndEvent}
     * using reflection. This works even if the concrete Logback version does not expose
     * a public {@code getName()} method.
     */
    private static String extractName(Object event) {
        try {
            Field f = event.getClass().getDeclaredField("name");
            f.setAccessible(true);
            Object v = f.get(event);
            return v == null ? null : v.toString();
        } catch (NoSuchFieldException nsfe) {
            // If the field is not called "name", try a fallback that many Logback versions use.
            try {
                Field f = event.getClass().getDeclaredField("elementName");
                f.setAccessible(true);
                Object v = f.get(event);
                return v == null ? null : v.toString();
            } catch (Exception e) {
                throw new RuntimeException("Unable to extract element name from event", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to extract element name from event", e);
        }
    }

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
    @Test
    void getSaxEventList_returnsRecordedEvents_afterRecordEvents() throws Exception {
        // -----------------------------------------------------------------
        // given – a tiny XML document
        // -----------------------------------------------------------------
        String xml = "<root>Hello</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // -----------------------------------------------------------------
        // when – the recorder parses the document
        // -----------------------------------------------------------------
        recorder.recordEvents(is);
        List<SaxEvent> events = recorder.getSaxEventList();
        // -----------------------------------------------------------------
        // then – the list is populated and contains the expected event types
        // -----------------------------------------------------------------
        assertNotNull(events, "The returned list must never be null");
        assertFalse(events.isEmpty(), "The list should contain events after parsing");
        // The first non‑document event should be a StartEvent for the <root> element.
        boolean foundRootStart = events.stream().filter(e -> e instanceof StartEvent).map(e -> extractName(e)).anyMatch(name -> "root".equals(name));
        assertTrue(foundRootStart, "A StartEvent for the <root> element should be present");
        // There must be a BodyEvent containing the text "Hello".
        boolean foundBody = events.stream().filter(e -> e instanceof BodyEvent).map(e -> ((BodyEvent) e).getText()).anyMatch(text -> "Hello".equals(text));
        assertTrue(foundBody, "A BodyEvent with the text 'Hello' should be present");
        // The list should contain at least a StartEvent and an EndEvent for <root>.
        long startCount = events.stream().filter(e -> e instanceof StartEvent).count();
        long endCount = events.stream().filter(e -> e instanceof EndEvent).count();
        assertEquals(1, startCount, "Exactly one StartEvent for <root> is expected");
        assertEquals(1, endCount, "Exactly one EndEvent for </root> is expected");
    }

    /**
     * Ensure that repeated calls to {@code getSaxEventList()} return the same
     * list instance (i.e. the recorder does not create a new list each time).
     */
    @Test
    void getSaxEventList_returnsSameInstance_onMultipleCalls() throws Exception {
        // Record something first so the list is not empty.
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
        // Create a mock SaxEvent and add it directly.
        SaxEvent dummy = mock(SaxEvent.class);
        list.add(dummy);
        // Retrieve the list again and verify the dummy is still present.
        List<SaxEvent> again = recorder.getSaxEventList();
        assertTrue(again.contains(dummy), "Modifications to the returned list must be reflected later");
    }

    @Test
    void getSaxEventList_clearingListEmptiesRecorderState() throws Exception {
        // Record a tiny document first.
        String xml = "<root/>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(is);
        List<SaxEvent> list = recorder.getSaxEventList();
        assertFalse(list.isEmpty(), "List should contain events after parsing");
        // Clear the list and verify the recorder sees an empty collection.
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
        // Expected order: START_DOCUMENT, START(root), START(item), CHARACTERS, END(item), END(root), END_DOCUMENT
        assertEquals(7, events.size(), "Seven events are expected for the nested XML");
        // Helper lambdas for readability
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
        // First document <a/>
        recorder.recordEvents(new ByteArrayInputStream("<a/>".getBytes(StandardCharsets.UTF_8)));
        // Second document <b/>
        recorder.recordEvents(new ByteArrayInputStream("<b/>".getBytes(StandardCharsets.UTF_8)));
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(8, events.size(), "Two parses should yield eight events (2 × (START_DOC, START, END, END_DOC))");
        // Verify the sequence for the first document.
        assertInstanceOf(StartEvent.class, events.get(0));
        assertInstanceOf(StartEvent.class, events.get(1));
        assertEquals("a", extractName(events.get(1)));
        assertInstanceOf(EndEvent.class, events.get(2));
        assertEquals("a", extractName(events.get(2)));
        assertInstanceOf(EndEvent.class, events.get(3));
        // Verify the sequence for the second document.
        assertInstanceOf(StartEvent.class, events.get(4));
        assertInstanceOf(StartEvent.class, events.get(5));
        assertEquals("b", extractName(events.get(5)));
        assertInstanceOf(EndEvent.class, events.get(6));
        assertEquals("b", extractName(events.get(6)));
        assertInstanceOf(EndEvent.class, events.get(7));
    }

    @Test
    void getSaxEventList_preservesExternalModifications_acrossSubsequentParses() throws Exception {
        // Parse first document.
        recorder.recordEvents(new ByteArrayInputStream("<a/>".getBytes(StandardCharsets.UTF_8)));
        // Add a dummy event.
        SaxEvent dummy = mock(SaxEvent.class);
        List<SaxEvent> listBefore = recorder.getSaxEventList();
        listBefore.add(dummy);
        // Parse second document.
        recorder.recordEvents(new ByteArrayInputStream("<b/>".getBytes(StandardCharsets.UTF_8)));
        // The dummy must still be present.
        List<SaxEvent> after = recorder.getSaxEventList();
        assertTrue(after.contains(dummy), "Dummy event added after first parse must survive the second parse");
    }

    @Test
    void getSaxEventList_containsPartialEvents_whenParsingMalformedXml() {
        // <unclosed> never closed
        String malformed = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
        JoranException thrown = assertThrows(JoranException.class, () -> recorder.recordEvents(is), "Parsing malformed XML must throw JoranException");
        // After the exception, the list should contain events up to the point of failure.
        List<SaxEvent> events = recorder.getSaxEventList();
        // Expected: START_DOCUMENT, START(root), START(unclosed)
        assertTrue(events.size() >= 3, "At least three events should be recorded before failure");
        assertInstanceOf(StartEvent.class, events.get(0));
        assertInstanceOf(StartEvent.class, events.get(1));
        assertEquals("root", extractName(events.get(1)));
        assertInstanceOf(StartEvent.class, events.get(2));
        assertEquals("unclosed", extractName(events.get(2)), "The unclosed element start should be recorded before the parser aborts");
    }

    @Test
    void getSaxEventList_canRecoverAfterError_byClearingAndParsingAgain() throws Exception {
        // First, cause a parsing error.
        String malformed = "<root><unclosed></root>";
        InputStream bad = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
        try {
            recorder.recordEvents(bad);
        } catch (JoranException ignored) {
        }
        // Clear the internal list.
        recorder.getSaxEventList().clear();
        assertTrue(recorder.getSaxEventList().isEmpty(), "List must be empty after clear()");
        // Now parse a well‑formed document.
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

    @Test
    void getSaxEventList_parsesViaInputSource_correctly() throws Exception {
        String xml = "<root/>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        recorder.recordEvents(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(3, events.size(), "Three events expected for <root/> parsed via InputSource");
        assertInstanceOf(StartEvent.class, events.get(0));
        assertInstanceOf(StartEvent.class, events.get(1));
        assertEquals("root", extractName(events.get(1)));
        assertInstanceOf(EndEvent.class, events.get(2));
    }

    @Test
    void getSaxEventList_sharedInstance_betweenInputSourceAndOtherCalls() throws Exception {
        // Obtain list reference and add a dummy event.
        SaxEvent dummy = mock(SaxEvent.class);
        List<SaxEvent> before = recorder.getSaxEventList();
        before.add(dummy);
        // Parse via InputSource.
        String xml = "<root/>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        recorder.recordEvents(source);
        // Verify dummy is still present at the beginning.
        List<SaxEvent> after = recorder.getSaxEventList();
        assertTrue(after.get(0) == dummy, "The dummy event added before parsing must remain at index 0");
        // The rest of the list should contain the three events produced by the parse.
        assertEquals(4, after.size(), "List size should be dummy + three events from parsing");
    }
}
