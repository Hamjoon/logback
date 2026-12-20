package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.xml.sax.Locator;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getLocator_Test {

    private SaxEventInterpreter interpreter;

    @Mock
    private Context mockContext;

    @Mock
    private RuleStore mockRuleStore;

    private ElementPath elementPath;

    private List<SaxEvent> saxEvents;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks created by @Mock annotations
        // (MockitoExtension already opens them, but we keep the explicit call for clarity)
        // MockitoAnnotations.openMocks(this); // not needed with @ExtendWith
        // Simple concrete objects for parameters that do not need mocking
        // empty path
        elementPath = new ElementPath();
        // no events
        saxEvents = new ArrayList<>();
        // Construct the class under test with mocked dependencies
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, saxEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure a clean state for the next test
        interpreter = null;
    }

    @Test
    void getLocator_returnsNullWhenLocatorNotSet() {
        // Given – interpreter created but no locator supplied
        // When
        Locator result = interpreter.getLocator();
        // Then
        assertNull(result, "Locator should be null when not set");
    }

    @Test
    void getLocator_returnsLocatorSetBySetDocumentLocator() {
        // Given
        Locator mockLocator = mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);
        // When
        Locator result = interpreter.getLocator();
        // Then
        assertSame(mockLocator, result, "Locator returned should be the same instance set via setDocumentLocator");
    }

    @Test
    void getLocator_returnsNullAfterExplicitResetToNull() {
        // Given – a locator is first set (to ensure the reset really clears it)
        Locator mockLocator = mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);
        // When – reset to null
        interpreter.setDocumentLocator(null);
        // Then
        assertNull(interpreter.getLocator(), "Locator should be null after explicitly resetting it to null");
    }

    @Test
    void getLocator_returnsMostRecentLocatorWhenOverwritten() {
        // Given – first locator
        Locator firstLocator = mock(Locator.class);
        interpreter.setDocumentLocator(firstLocator);
        // And – second locator
        Locator secondLocator = mock(Locator.class);
        interpreter.setDocumentLocator(secondLocator);
        // When
        Locator result = interpreter.getLocator();
        // Then
        assertSame(secondLocator, result, "Locator should be the most recently set instance (secondLocator)");
    }

    @Test
    void getLocator_remainsUnchangedAfterProcessingUnrelatedEvents() {
        // Given – a locator is set
        Locator mockLocator = mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);
        // Mock the SAX‑event objects; their internal behaviour is irrelevant for this test
        StartEvent mockStartEvent = mock(StartEvent.class);
        BodyEvent mockBodyEvent = mock(BodyEvent.class);
        EndEvent mockEndEvent = mock(EndEvent.class);
        // When – invoke a series of unrelated methods
        interpreter.startDocument();
        interpreter.startElement(mockStartEvent);
        interpreter.characters(mockBodyEvent);
        interpreter.endElement(mockEndEvent);
        // Then – the locator must still be the original instance
        assertSame(mockLocator, interpreter.getLocator(), "Locator should remain unchanged after processing unrelated SAX events");
    }
}
