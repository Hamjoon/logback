package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StartEvent_toString_Test {

    @Mock
    Locator // mocked locator used by the event
    locator;

    // instance under test
    private StartEvent startEvent;

    // attribute collection supplied to the event
    private AttributesImpl attrs;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the locator – the toString() method reads line/column numbers.
        when(locator.getLineNumber()).thenReturn(10);
        when(locator.getColumnNumber()).thenReturn(20);
        // Prepare a simple attribute set (localName = "attr", value = "value").
        attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        // Build the StartEvent. The constructor is package‑private, so we can call it directly.
        startEvent = new StartEvent(// elementPath – not used by toString()
        new ElementPath(), // namespaceURI (empty for test)
        "", // localName (empty for test)
        "", // qName – the value we expect in the output
        "testElement", attrs, locator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references – not strictly required but keeps the test tidy.
        startEvent = null;
        attrs = null;
    }

    @Test
    void toString_includesQNameAndSingleAttributeAndLocation() {
        // WHEN
        String result = startEvent.toString();
        // THEN
        String expected = "StartEvent(testElement attr=\"value\")  [10,20]";
        assertEquals(expected, result);
    }

    @Test
    void toString_includesAllAttributesWhenMultiplePresent() {
        // GIVEN – add a second attribute
        attrs.addAttribute("", "second", "second", "CDATA", "secondValue");
        // Re‑create the event so that it captures the updated attribute list.
        startEvent = new StartEvent(new ElementPath(), "", "", "testElement", attrs, locator);
        // WHEN
        String result = startEvent.toString();
        // THEN – order of attributes follows the order they were added.
        String expected = "StartEvent(testElement attr=\"value\" second=\"secondValue\")  [10,20]";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("NullAttributes – attributes field is null, only qName and location are shown")
    void toString_nullAttributes_omitsAttributeSection() {
        // GIVEN: construct event with a null attribute collection
        startEvent = new StartEvent(new ElementPath(), "", "", "testElement", // attributes = null
        null, locator);
        // WHEN
        String result = startEvent.toString();
        // THEN
        String expected = "StartEvent(testElement)  [10,20]";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("NullLocator – locator is null, toString() should throw NullPointerException")
    void toString_nullLocator_throwsNPE() {
        // GIVEN: event with a null locator (attributes can be null as they are not used)
        startEvent = new StartEvent(new ElementPath(), "", "", "testElement", null, // locator = null
        null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, startEvent::toString, "Expected NullPointerException when locator is null");
    }

    @Test
    @DisplayName("AttributesLengthThrows – getLength() throws, exception propagates")
    void toString_attributesLengthThrows_propagatesException() {
        // GIVEN: mock Attributes that throws on getLength()
        Attributes attributesMock = mock(Attributes.class);
        when(attributesMock.getLength()).thenThrow(new RuntimeException("boom"));
        // Stub locator as usual
        when(locator.getLineNumber()).thenReturn(5);
        when(locator.getColumnNumber()).thenReturn(10);
        startEvent = new StartEvent(new ElementPath(), "", "", "testElement", attributesMock, locator);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, startEvent::toString);
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("AttributesLocalNameThrows – getLocalName(i) throws, exception propagates")
    void toString_attributesLocalNameThrows_propagatesException() {
        // GIVEN: mock Attributes that returns length 1 but throws on getLocalName(0)
        Attributes attributesMock = mock(Attributes.class);
        when(attributesMock.getLength()).thenReturn(1);
        when(attributesMock.getLocalName(0)).thenThrow(new RuntimeException("localName error"));
        // getValue should not be called, but stub to avoid unexpected NPE
        when(attributesMock.getValue(anyInt())).thenReturn("unused");
        when(locator.getLineNumber()).thenReturn(5);
        when(locator.getColumnNumber()).thenReturn(10);
        startEvent = new StartEvent(new ElementPath(), "", "", "testElement", attributesMock, locator);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, startEvent::toString);
        assertEquals("localName error", ex.getMessage());
    }

    @Test
    @DisplayName("AttributesValueThrows – getValue(i) throws, exception propagates")
    void toString_attributesValueThrows_propagatesException() {
        // GIVEN: mock Attributes that returns length 1, local name ok, but value throws
        Attributes attributesMock = mock(Attributes.class);
        when(attributesMock.getLength()).thenReturn(1);
        when(attributesMock.getLocalName(0)).thenReturn("attr");
        when(attributesMock.getValue(0)).thenThrow(new RuntimeException("value error"));
        when(locator.getLineNumber()).thenReturn(5);
        when(locator.getColumnNumber()).thenReturn(10);
        startEvent = new StartEvent(new ElementPath(), "", "", "testElement", attributesMock, locator);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, startEvent::toString);
        assertEquals("value error", ex.getMessage());
    }
}
