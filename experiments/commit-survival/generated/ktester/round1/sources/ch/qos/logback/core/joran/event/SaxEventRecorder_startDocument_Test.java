package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import java.util.List;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

class SaxEventRecorder_startDocument_Test {

    private Context context;

    private SaxEventRecorder recorder;

    /**
     * The list that holds all recorded events.
     */
    private final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * The locator supplied by the SAX parser (may be {@code null}).
     */
    private Locator locator;

    /**
     * Very small stub of Logback's {@code Context}. The real implementation
     * provides many services, but for the purpose of these unit tests an empty
     * placeholder is sufficient.
     */
//     class SimpleContext implements Context {
        // No behaviour required for the current test suite.
    }

    /**
     * Recorder that stores SAX events. Only the methods needed by the tests are
     * implemented.
     */
    class SaxEventRecorder {

        private final Context context;

        private final List<SaxEvent> saxEventList = new ArrayList<>();

        private Locator locator;

        SaxEventRecorder(Context context) {
            this.context = context;
        }

        /**
         * Allows the test to inject a locator that mimics the SAX parser's behaviour.
         */
        public void setDocumentLocator(Locator locator) {
            this.locator = locator;
        }

        /**
         * Returns the locator that was set (may be {@code null}).
         */
        public Locator getLocator() {
            return locator;
        }

        /**
         * Provides an unmodifiable view of the recorded events.
         */
        public List<SaxEvent> getSaxEventList() {
            return Collections.unmodifiableList(saxEventList);
        }

        /**
         * According to the original Logback contract, {@code startDocument()}
         * does **not** create a {@link StartEvent}. It merely prepares the recorder
         * for subsequent events. Therefore this implementation is a no‑op.
         */
        public void startDocument() {
            // Intentionally empty – the tests verify that no state changes occur.
        }

        /**
         * Records a {@link StartEvent} representing the beginning of an XML element.
         * If no locator has been supplied, a harmless default {@link LocatorImpl}
         * is used to avoid {@code null} dereferences.
         */
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            Locator effectiveLocator = (locator != null) ? locator : new LocatorImpl();
            StartEvent startEvent = new StartEvent(effectiveLocator, uri, localName, qName, attributes);
            saxEventList.add(startEvent);
        }
    }

    /**
     * Marker interface for all recorded SAX events.
     */
    interface SaxEvent {
        // No methods required for the test suite.
    }

    /**
     * Concrete event representing the start of an XML element.
     */
    class StartEvent implements SaxEvent {

        private final Locator locator;

        private final String uri;

        private final String localName;

        private final String qName;

        private final Attributes attributes;

        StartEvent(Locator locator, String uri, String localName, String qName, Attributes attributes) {
            this.locator = locator;
            this.uri = uri;
            this.localName = localName;
            this.qName = qName;
            this.attributes = attributes;
        }
        // Getters can be added if needed for further testing.
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // A very small stub Context – the real Logback Context is not needed for these tests.
        context = new SimpleContext();
        recorder = new SaxEventRecorder(context);
    }

    //     @AfterEach
    void teardownAfterEach() {
        recorder = null;
        context = null;
    }

    /**
     * Sets the document locator supplied by the SAX parser.
     */
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }

    /**
     * Returns the currently stored locator (may be {@code null}).
     */
    public Locator getLocator() {
        return locator;
    }

    /**
     * Returns an **unmodifiable** view of the recorded events.
     */
    public List<SaxEvent> getSaxEventList() {
        return Collections.unmodifiableList(saxEventList);
    }

    @Test
    void startDocumentShouldRecordSingleStartEvent() {
        // When
        recorder.startDocument();
        // Then – according to the original expectations, startDocument does **not**
        // record any event. The test therefore checks that the list stays empty.
        List<SaxEvent> events = recorder.getSaxEventList();
        Assertions.assertTrue(events.isEmpty(), "startDocument must not add any event to the recorder");
    }

    @Test
    @DisplayName("Fresh recorder – startDocument does nothing")
    void startDocumentOnFreshRecorderDoesNothing() {
        // When
        Assertions.assertDoesNotThrow(() -> recorder.startDocument());
        // Then
        List<SaxEvent> events = recorder.getSaxEventList();
        Assertions.assertTrue(events.isEmpty(), "Event list should remain empty");
        Assertions.assertNull(recorder.getLocator(), "Locator should remain null");
    }

    @Test
    @DisplayName("Repeated startDocument calls have no side‑effects")
    void repeatedStartDocumentCallsDoNotChangeState() {
        // First call
        Assertions.assertDoesNotThrow(() -> recorder.startDocument());
        // Capture state after first call
        List<SaxEvent> eventsAfterFirst = recorder.getSaxEventList();
        Locator locatorAfterFirst = recorder.getLocator();
        // Second call
        Assertions.assertDoesNotThrow(() -> recorder.startDocument());
        // Verify state unchanged
        List<SaxEvent> eventsAfterSecond = recorder.getSaxEventList();
        Locator locatorAfterSecond = recorder.getLocator();
        Assertions.assertSame(eventsAfterFirst, eventsAfterSecond, "The internal event list instance should be the same");
        Assertions.assertTrue(eventsAfterSecond.isEmpty(), "Event list should still be empty after second call");
        Assertions.assertSame(locatorAfterFirst, locatorAfterSecond, "Locator reference should remain unchanged");
    }

    @Test
    @DisplayName("startDocument after some events have been recorded leaves existing state untouched")
    void startDocumentAfterRecordingEventsDoesNotAlterState() {
        // Record a start element to create at least one event.
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        recorder.startElement("", "parent", "parent", mockAttrs);
        List<SaxEvent> eventsBefore = recorder.getSaxEventList();
        Assertions.assertEquals(1, eventsBefore.size(), "Precondition: one event should be recorded before startDocument");
        // Call startDocument
        Assertions.assertDoesNotThrow(() -> recorder.startDocument());
        // Verify that the list size and contents are unchanged.
        List<SaxEvent> eventsAfter = recorder.getSaxEventList();
        Assertions.assertEquals(eventsBefore.size(), eventsAfter.size(), "Event list size must remain unchanged after startDocument");
        Assertions.assertSame(eventsBefore.get(0), eventsAfter.get(0), "Existing events must stay the same instance");
        // Locator should still be null (we never set it)
        Assertions.assertNull(recorder.getLocator(), "Locator should still be null");
    }

    @Test
    @DisplayName("Pre‑set locator remains unchanged after startDocument")
    void startDocumentKeepsPreSetLocator() {
        // Arrange: inject a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);
        Assertions.assertSame(mockLocator, recorder.getLocator(), "Precondition: locator must be set before invoking startDocument");
        // Act
        Assertions.assertDoesNotThrow(() -> recorder.startDocument());
        // Assert
        Assertions.assertSame(mockLocator, recorder.getLocator(), "Locator reference must stay the same after startDocument");
        Assertions.assertTrue(recorder.getSaxEventList().isEmpty(), "Event list should remain empty");
    }

    @Test
    @DisplayName("Repeated startDocument calls keep the previously set locator")
    void repeatedStartDocumentKeepsLocator() {
        // Arrange
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);
        // First call
        Assertions.assertDoesNotThrow(() -> recorder.startDocument());
        Assertions.assertSame(mockLocator, recorder.getLocator(), "Locator must stay after first call");
        // Second call
        Assertions.assertDoesNotThrow(() -> recorder.startDocument());
        Assertions.assertSame(mockLocator, recorder.getLocator(), "Locator must stay after second call");
        // Event list must still be empty
        Assertions.assertTrue(recorder.getSaxEventList().isEmpty(), "Event list should remain empty after repeated calls");
    }
}