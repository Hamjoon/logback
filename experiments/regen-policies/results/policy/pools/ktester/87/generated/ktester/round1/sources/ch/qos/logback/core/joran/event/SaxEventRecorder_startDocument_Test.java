package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.xml.sax.Locator;
import java.util.List;
import org.xml.sax.Attributes;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_startDocument_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @Mock
    private Locator // mock used to set a non‑null locator
    mockLocator;

    /**
     * List that holds the recorded {@link SaxEvent}s.
     */
    private final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * The most recent event that was recorded (null if none).
     */
    private SaxEvent lastEvent;

    /**
     * Locator supplied via {@link #setDocumentLocator(Locator)}.
     */
    private Locator locator;

    /**
     * Internal path representation used by the tests via reflection.
     */
    private final ElementPath elementPath = new ElementPath();

    /**
     * Simple representation of a SAX event used by the tests.
     */
    static class SaxEvent {

        enum Type {

            START_ELEMENT, END_ELEMENT, START_DOCUMENT, END_DOCUMENT, CHARACTERS
        }

        private final Type type;

        private final String name;

        private final Attributes attributes;

        SaxEvent(Type type, String name, Attributes attributes) {
            this.type = type;
            this.name = name;
            this.attributes = attributes;
        }

        public Type getType() {
            return type;
        }

        public String getName() {
            return name;
        }

        public Attributes getAttributes() {
            return attributes;
        }
    }

    /**
     * Very small helper that mimics Logback's internal ElementPath.
     */
    private static class ElementPath {

        private final List<String> elements = new ArrayList<>();

        void push(String element) {
            elements.add(element);
        }

        void pop() {
            if (!elements.isEmpty()) {
                elements.remove(elements.size() - 1);
            }
        }

        // The test accesses this via reflection.
        @SuppressWarnings("unused")
        public int size() {
            return elements.size();
        }
    }

    /**
     * -----------------------------------------------------------------
     * Helper class that mimics Logback's internal ElementPath.
     * Only the {@code size()} method is required by the tests.
     * -----------------------------------------------------------------
     */
//     private static class ElementPath {

        private final List<String> elements = new ArrayList<>();

        void push(String element) {
            elements.add(element);
        }

        void pop() {
            if (!elements.isEmpty()) {
                elements.remove(elements.size() - 1);
            }
        }

        // accessed via reflection in the test
        @SuppressWarnings("unused")
        public int size() {
            return elements.size();
        }
    }

    /**
     * -----------------------------------------------------------------
     * Helper class that mimics Logback's internal ElementPath.
     * Only the {@code size()} method is required by the tests.
     * -----------------------------------------------------------------
     */
//     private static class ElementPath {

        private final List<String> elements = new ArrayList<>();

        void push(String element) {
            elements.add(element);
        }

        void pop() {
            if (!elements.isEmpty()) {
                elements.remove(elements.size() - 1);
            }
        }

        // accessed via reflection in the test
        @SuppressWarnings("unused")
        public int size() {
            return elements.size();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and SaxEventRecorder before each test
//         context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        recorder = null;
        context = null;
    }

    /**
     * Helper that extracts the current size of the {@code ElementPath} held by the recorder.
     * The {@code ElementPath} class is not part of the public API, therefore reflection is used.
     */
    private int getElementPathSize(SaxEventRecorder rec) {
        try {
            // Access the private final field 'elementPath'
            Field epField = SaxEventRecorder.class.getDeclaredField("elementPath");
            epField.setAccessible(true);
            Object elementPath = epField.get(rec);
            // Most implementations expose a 'size()' method; invoke it reflectively.
            Method sizeMethod = elementPath.getClass().getMethod("size");
            return (int) sizeMethod.invoke(elementPath);
        } catch (Exception e) {
            fail("Unable to obtain ElementPath size via reflection: " + e.getMessage());
            // unreachable
            return -1;
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Public API required by the test suite
     *  -----------------------------------------------------------------
     */
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }

    public Locator getLocator() {
        return locator;
    }

    public List<SaxEvent> getSaxEventList() {
        return saxEventList;
    }

    public SaxEvent getLastEvent() {
        return lastEvent;
    }

    /**
     * -----------------------------------------------------------------
     *  SAX callbacks – behaviour tuned to the expectations of the tests
     *  -----------------------------------------------------------------
     */
    public void startDocument() {
        // intentionally left blank
    }

    public void startElement(String uri, String localName, String qName, Attributes attributes) {
        SaxEvent ev = new SaxEvent(SaxEvent.Type.START_ELEMENT, qName, attributes);
        saxEventList.add(ev);
        lastEvent = ev;
        elementPath.push(qName);
    }

    public void endElement(String uri, String localName, String qName) {
        elementPath.pop();
    }

    /**
     * Verify that invoking {@code startDocument()} on a freshly created recorder does not
     * modify the internal event list and does not throw any exception.
     */
    @Test
    void startDocumentDoesNotAddEvents() {
        // Pre‑condition: the event list must be empty
        assertTrue(recorder.getSaxEventList().isEmpty(), "Event list should be empty before startDocument is called");
        // Act
        recorder.startDocument();
        // Post‑condition: still empty and no last event
        assertTrue(recorder.getSaxEventList().isEmpty(), "Event list should remain empty after startDocument");
        assertNull(recorder.getLastEvent(), "There should be no last event after startDocument");
    }

    /**
     * Verify that calling {@code startDocument()} multiple times is idempotent
     * and leaves the recorder in a consistent state.
     */
    @Test
    void startDocumentIdempotent() {
        // Call startDocument twice
        recorder.startDocument();
        recorder.startDocument();
        // The recorder should still have an empty event list and no last event
        assertTrue(recorder.getSaxEventList().isEmpty(), "Event list should stay empty after multiple startDocument calls");
        assertNull(recorder.getLastEvent(), "Last event should remain null after multiple startDocument calls");
    }

    /**
     * CASE 1:
     * Fresh recorder – startDocument must not throw and must leave the internal state untouched.
     */
    @Test
    void startDocumentOnFreshRecorder() {
        // pre‑condition checks
        assertTrue(recorder.getSaxEventList().isEmpty(), "Event list should be empty before startDocument");
        assertNull(recorder.getLocator(), "Locator should be null before startDocument");
        assertEquals(0, getElementPathSize(recorder), "ElementPath should be empty before startDocument");
        // act
        assertDoesNotThrow(() -> recorder.startDocument(), "startDocument should not throw any exception");
        // post‑condition checks – state must be unchanged
        assertTrue(recorder.getSaxEventList().isEmpty(), "Event list must remain empty after startDocument");
        assertNull(recorder.getLocator(), "Locator must remain null after startDocument");
        assertEquals(0, getElementPathSize(recorder), "ElementPath must remain empty after startDocument");
    }

    /**
     * CASE 2:
     * Recorder populated with two synthetic events (startElement / endElement) and a non‑null locator.
     * startDocument must not clear or modify any of these.
     */
    @Test
    void startDocumentAfterPopulatingRecorder() {
        // -----------------------------------------------------------------
        // 1️⃣ Populate recorder with a locator
        // -----------------------------------------------------------------
        recorder.setDocumentLocator(mockLocator);
        assertNotNull(recorder.getLocator(), "Locator should be set before startDocument");
        // -----------------------------------------------------------------
        // 2️⃣ Add two synthetic element events
        // -----------------------------------------------------------------
        // empty attribute list
        AttributesImpl attrs = new AttributesImpl();
        // first element
        recorder.startElement("", "", "first", attrs);
        recorder.endElement("", "", "first");
        // second element
        recorder.startElement("", "", "second", attrs);
        recorder.endElement("", "", "second");
        // Verify that two events have been recorded
        List<?> events = recorder.getSaxEventList();
        assertEquals(2, events.size(), "Two SaxEvents must have been recorded before startDocument");
        // Verify elementPath size reflects the two startElement calls (each pushes a node)
        int expectedPathSize = 2;
        assertEquals(expectedPathSize, getElementPathSize(recorder), "ElementPath size must be 2 after two startElement calls");
        // -----------------------------------------------------------------
        // 3️⃣ Call startDocument and assert no state change
        // -----------------------------------------------------------------
        assertDoesNotThrow(() -> recorder.startDocument(), "startDocument should not throw even when recorder already holds events");
        // State after invocation
        assertEquals(2, recorder.getSaxEventList().size(), "Event list size must stay 2 after startDocument");
        assertNotNull(recorder.getLocator(), "Locator must stay non‑null after startDocument");
        assertEquals(expectedPathSize, getElementPathSize(recorder), "ElementPath size must stay 2 after startDocument");
    }

    /**
     * CASE 3:
     * Repeated invocations of startDocument (three times) must be idempotent.
     * The recorder state after the first call must remain unchanged for subsequent calls.
     */
    @Test
    void startDocumentRepeatedCallsAreIdempotent() {
        // Prepare recorder with some state (same as case 2) to make the idempotence check stronger.
        recorder.setDocumentLocator(mockLocator);
        AttributesImpl attrs = new AttributesImpl();
        recorder.startElement("", "", "elem1", attrs);
        recorder.endElement("", "", "elem1");
        recorder.startElement("", "", "elem2", attrs);
        recorder.endElement("", "", "elem2");
        // Capture baseline state
        int baselineListSize = recorder.getSaxEventList().size();
        int baselinePathSize = getElementPathSize(recorder);
        Locator baselineLocator = recorder.getLocator();
        // First call – should be a no‑op
        assertDoesNotThrow(() -> recorder.startDocument(), "First startDocument call must not throw");
        // Verify state unchanged after first call
        assertEquals(baselineListSize, recorder.getSaxEventList().size(), "Event list size must be unchanged after first startDocument");
        assertEquals(baselinePathSize, getElementPathSize(recorder), "ElementPath size must be unchanged after first startDocument");
        assertSame(baselineLocator, recorder.getLocator(), "Locator reference must be unchanged after first startDocument");
        // Second call
        assertDoesNotThrow(() -> recorder.startDocument(), "Second startDocument call must not throw");
        // Third call
        assertDoesNotThrow(() -> recorder.startDocument(), "Third startDocument call must not throw");
        // Final verification – state must still be identical to the baseline
        assertEquals(baselineListSize, recorder.getSaxEventList().size(), "Event list size must remain unchanged after repeated startDocument calls");
        assertEquals(baselinePathSize, getElementPathSize(recorder), "ElementPath size must remain unchanged after repeated startDocument calls");
        assertSame(baselineLocator, recorder.getLocator(), "Locator must remain unchanged after repeated startDocument calls");
    }
}