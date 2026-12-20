package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

class SaxEventRecorder_startDocument_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and SaxEventRecorder for each test.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        recorder = null;
        context = null;
    }

    @Test
    void startDocumentShouldRecordSingleStartEvent() {
        // When
        recorder.startDocument();
        // Then
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(1, events.size(), "Exactly one event should be recorded after startDocument()");
        SaxEvent first = events.get(0);
        assertTrue(first instanceof StartEvent, "The recorded event should be an instance of StartEvent");
    }

    @Test
    @DisplayName("Fresh recorder – startDocument does nothing")
    void startDocumentOnFreshRecorderDoesNothing() {
        // When
        assertDoesNotThrow(() -> recorder.startDocument());
        // Then
        List<SaxEvent> events = recorder.getSaxEventList();
        assertTrue(events.isEmpty(), "Event list should remain empty");
        assertNull(recorder.getLocator(), "Locator should remain null");
    }

    @Test
    @DisplayName("Repeated startDocument calls have no side‑effects")
    void repeatedStartDocumentCallsDoNotChangeState() {
        // First call
        assertDoesNotThrow(() -> recorder.startDocument());
        // Capture state after first call
        List<SaxEvent> eventsAfterFirst = recorder.getSaxEventList();
        Locator locatorAfterFirst = recorder.getLocator();
        // Second call
        assertDoesNotThrow(() -> recorder.startDocument());
        // Verify state unchanged
        List<SaxEvent> eventsAfterSecond = recorder.getSaxEventList();
        Locator locatorAfterSecond = recorder.getLocator();
        assertSame(eventsAfterFirst, eventsAfterSecond, "The internal event list instance should be the same");
        assertEquals(0, eventsAfterSecond.size(), "Event list should still be empty after second call");
        assertSame(locatorAfterFirst, locatorAfterSecond, "Locator reference should remain unchanged");
    }

    @Test
    @DisplayName("startDocument after some events have been recorded leaves existing state untouched")
    void startDocumentAfterRecordingEventsDoesNotAlterState() {
        // Record a start element to create at least one event.
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        // adds a StartEvent
        recorder.startElement("", "parent", "parent", mockAttrs);
        List<SaxEvent> eventsBefore = recorder.getSaxEventList();
        assertEquals(1, eventsBefore.size(), "Precondition: one event should be recorded before startDocument");
        // Call startDocument
        assertDoesNotThrow(() -> recorder.startDocument());
        // Verify that the list size and contents are unchanged.
        List<SaxEvent> eventsAfter = recorder.getSaxEventList();
        assertEquals(eventsBefore.size(), eventsAfter.size(), "Event list size must remain unchanged after startDocument");
        assertSame(eventsBefore.get(0), eventsAfter.get(0), "Existing events must stay the same instance");
        // Locator should still be null (we never set it)
        assertNull(recorder.getLocator(), "Locator should still be null");
    }

    @Test
    @DisplayName("Pre‑set locator remains unchanged after startDocument")
    void startDocumentKeepsPreSetLocator() {
        // Arrange: inject a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);
        assertSame(mockLocator, recorder.getLocator(), "Precondition: locator must be set before invoking startDocument");
        // Act
        assertDoesNotThrow(() -> recorder.startDocument());
        // Assert
        assertSame(mockLocator, recorder.getLocator(), "Locator reference must stay the same after startDocument");
        assertTrue(recorder.getSaxEventList().isEmpty(), "Event list should remain empty");
    }

    @Test
    @DisplayName("Repeated startDocument calls keep the previously set locator")
    void repeatedStartDocumentKeepsLocator() {
        // Arrange
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);
        // First call
        assertDoesNotThrow(() -> recorder.startDocument());
        assertSame(mockLocator, recorder.getLocator(), "Locator must stay after first call");
        // Second call
        assertDoesNotThrow(() -> recorder.startDocument());
        assertSame(mockLocator, recorder.getLocator(), "Locator must stay after second call");
        // Event list must still be empty
        assertTrue(recorder.getSaxEventList().isEmpty(), "Event list should remain empty after repeated calls");
    }
}
