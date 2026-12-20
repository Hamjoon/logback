package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.util.Collections;
import java.util.List;
import ch.qos.logback.core.Context;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.LocatorImpl;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.BodyEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getLocator_Test {

    @Mock
    Context // logback Context (interface) – mocked
    mockContext;

    @Mock
    RuleStore // RuleStore – mocked
    mockRuleStore;

    @Mock
    Locator // SAX Locator – mocked
    mockLocator;

    // System under test
    SaxEventInterpreter interpreter;

    /**
     * Creates a fresh {@link SaxEventInterpreter} instance before each test.
     * Uses empty {@link ElementPath} and an empty list of {@link SaxEvent}
     * because they are not relevant for the {@code getLocator} behaviour.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Minimal, valid arguments for the constructor.
        ElementPath initialElementPath = new ElementPath();
        List<SaxEvent> emptyEventList = Collections.emptyList();
        // Instantiate the class under test.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialElementPath, emptyEventList);
    }

    /**
     * Creates a concrete {@link LocatorImpl} with the supplied line/column numbers.
     */
    private static LocatorImpl locatorImpl(int line, int column) {
        LocatorImpl li = new LocatorImpl();
        li.setLineNumber(line);
        li.setColumnNumber(column);
        return li;
    }

    @Test
    @DisplayName("getLocator() returns null before any locator is set")
    void getLocator_ReturnsNull_WhenNotSet() {
        // When no locator has been supplied, the internal field should be null.
        assertNull(interpreter.getLocator(), "Expected getLocator() to return null before setDocumentLocator is called");
    }

    @Test
    @DisplayName("getLocator() returns the same Locator that was set via setDocumentLocator")
    void getLocator_ReturnsSameInstance_AfterSetDocumentLocator() {
        // Arrange: set a mock Locator on the interpreter.
        interpreter.setDocumentLocator(mockLocator);
        // Act: retrieve the locator.
        Locator result = interpreter.getLocator();
        // Assert: the returned instance must be the same mock we set.
        assertSame(mockLocator, result, "getLocator() should return the exact Locator instance supplied to setDocumentLocator");
    }

    @Test
    @DisplayName("Second call to setDocumentLocator overwrites the first one")
    void getLocator_SecondSetOverridesFirst() {
        LocatorImpl first = locatorImpl(1, 1);
        LocatorImpl second = locatorImpl(20, 15);
        interpreter.setDocumentLocator(first);
        interpreter.setDocumentLocator(second);
        Locator result = interpreter.getLocator();
        assertSame(second, result, "The most recent Locator set via setDocumentLocator should be returned");
    }

    @Test
    @DisplayName("Explicitly resetting the locator to null makes getLocator() return null")
    void getLocator_ResetToNull() {
        interpreter.setDocumentLocator(mockLocator);
        // Reset to null
        interpreter.setDocumentLocator(null);
        assertNull(interpreter.getLocator(), "After setting the locator to null, getLocator() must return null");
    }

    @Test
    @DisplayName("Locator remains unchanged after startDocument()")
    void getLocator_UnchangedAfterStartDocument() {
        LocatorImpl locator = locatorImpl(3, 7);
        interpreter.setDocumentLocator(locator);
        // method under test does not manipulate locator
        interpreter.startDocument();
        assertSame(locator, interpreter.getLocator(), "Locator should stay the same after startDocument()");
    }

//     @Test
//     @DisplayName("Locator remains unchanged after startElement()")
//     void getLocator_UnchangedAfterStartElement() {
//         LocatorImpl locator = locatorImpl(12, 4);
//         interpreter.setDocumentLocator(locator);
//         // Build a minimal StartEvent using the public constructor signature.
//         ElementPath elementPath = new ElementPath();
//         Attributes attrs = mock(Attributes.class);
//         StartEvent startEvent = new StartEvent(elementPath, // element name
//         "root", // namespaceURI (empty)
//         "", // qName (empty)
//         "", attrs, locator);
//         interpreter.startElement(startEvent);
//         assertSame(locator, interpreter.getLocator(), "Locator should stay the same after startElement()");
//     }

//     @Test
//     @DisplayName("Locator remains unchanged after characters()")
//     void getLocator_UnchangedAfterCharacters() {
//         LocatorImpl locator = locatorImpl(6, 2);
//         interpreter.setDocumentLocator(locator);
//         // BodyEvent's constructor is package‑private; use a mock instead.
//         BodyEvent bodyEvent = mock(BodyEvent.class);
//         when(bodyEvent.getLocator()).thenReturn(locator);
//         when(bodyEvent.getBody()).thenReturn("hello");
//         interpreter.characters(bodyEvent);
//         assertSame(locator, interpreter.getLocator(), "Locator should stay the same after characters()");
//     }

//     @Test
//     @DisplayName("Locator remains unchanged after endElement()")
//     void getLocator_UnchangedAfterEndElement() {
//         LocatorImpl locator = locatorImpl(20, 10);
//         interpreter.setDocumentLocator(locator);
//         // Build a minimal EndEvent using the public constructor signature.
//         EndEvent endEvent = new // element name
//         EndEvent(// element name
//         "item", // namespaceURI (empty)
//         "", // qName (empty)
//         "", locator);
//         interpreter.endElement(endEvent);
//         assertSame(locator, interpreter.getLocator(), "Locator should stay the same after endElement()");
//     }
}