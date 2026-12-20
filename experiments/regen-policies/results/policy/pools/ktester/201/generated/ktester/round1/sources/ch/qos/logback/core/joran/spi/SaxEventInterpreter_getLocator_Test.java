package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.xml.sax.Locator;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.mockito.junit.jupiter.MockitoExtension;

// @ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getLocator_Test {

    private SaxEventInterpreter interpreter;

    @Mock
    private Context mockContext;

    @Mock
    private RuleStore mockRuleStore;

    private ElementPath elementPath;

    private List<SaxEvent> saxEvents;

    // Use a real, empty RuleStore – no need for mocking non‑existent methods.
    private RuleStore ruleStore;

    @BeforeEach
    void setupBeforeEach() {
        // initialise the objects required by SaxEventInterpreter
        // empty path
        elementPath = new ElementPath();
        // no pre‑recorded events
        saxEvents = new ArrayList<>();
        // concrete, empty RuleStore
//         ruleStore = new SimpleRuleStore();
        // construct the interpreter with the mocked Context and the real RuleStore
        interpreter = new SaxEventInterpreter(mockContext, ruleStore, elementPath, saxEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        interpreter = null;
    }

    @Test
    void getLocator_returnsNullWhenLocatorNotSet() {
        Locator result = interpreter.getLocator();
        assertNull(result, "Locator should be null when not set");
    }

    @Test
    void getLocator_returnsLocatorSetBySetDocumentLocator() {
        Locator mockLocator = mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);
        Locator result = interpreter.getLocator();
        assertSame(mockLocator, result, "Locator returned should be the same instance set via setDocumentLocator");
    }

    @Test
    void getLocator_returnsNullAfterExplicitResetToNull() {
        Locator mockLocator = mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);
        interpreter.setDocumentLocator(null);
        assertNull(interpreter.getLocator(), "Locator should be null after explicitly resetting it to null");
    }

    @Test
    void getLocator_returnsMostRecentLocatorWhenOverwritten() {
        Locator firstLocator = mock(Locator.class);
        interpreter.setDocumentLocator(firstLocator);
        Locator secondLocator = mock(Locator.class);
        interpreter.setDocumentLocator(secondLocator);
        Locator result = interpreter.getLocator();
        assertSame(secondLocator, result, "Locator should be the most recently set instance (secondLocator)");
    }

    @Test
    void getLocator_remainsUnchangedAfterProcessingUnrelatedEvents() {
        Locator mockLocator = mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);
        // Mock SAX‑event objects; their internal behaviour is irrelevant for this test
        StartEvent mockStartEvent = mock(StartEvent.class);
        BodyEvent mockBodyEvent = mock(BodyEvent.class);
        EndEvent mockEndEvent = mock(EndEvent.class);
        // Invoke a series of unrelated interpreter methods
        interpreter.startDocument();
        interpreter.startElement(mockStartEvent);
        interpreter.characters(mockBodyEvent);
        interpreter.endElement(mockEndEvent);
        // The locator must still be the original instance
        assertSame(mockLocator, interpreter.getLocator(), "Locator should remain unchanged after processing unrelated SAX events");
    }
}