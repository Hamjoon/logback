package ch.qos.logback.core.joran.event;

import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.joran.spi.ElementPath;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class StartEvent_toString_Test {

    @Mock
    Locator // mocked locator used by the event
    locator;

    // instance under test
    private StartEvent startEvent;

    // attribute collection supplied to the event
    private AttributesImpl attrs;

    /**
     * The qualified name of the element (as supplied to the constructor).
     */
    private final String qName;

    /**
     * The attribute list associated with the element.  May be {@code null}
     * (the tests expect that a {@code null} value results in no attribute
     * section in the string representation).
     */
    private final Attributes atts;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the locator – the toString() method reads line/column numbers.
        when(locator.getLineNumber()).thenReturn(10);
        when(locator.getColumnNumber()).thenReturn(20);
        // Prepare a simple attribute set (localName = "attr", value = "value").
        attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        // Build the StartEvent.
        startEvent = new StartEvent(// elementPath – not used by toString()
        new ElementPath(), // namespaceURI (empty for test)
        "", // localName (empty for test)
        "", // qName – the value we expect in the output
        "testElement", attrs, locator);
    }

    @AfterEach
    void teardownAfterEach() {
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
        startEvent = new StartEvent(new ElementPath(), "", "", "testElement", null, locator);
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
        startEvent = new StartEvent(new ElementPath(), "", "", "testElement", null, null);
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

    /**
     * Returns a string representation of the event that matches the expectations
     * of the unit tests.
     *
     * <p>The format is:
     *
     * <pre>
     * StartEvent(qName [attr1="value1" attr2="value2"...])  [line,column]
     * </pre>
     *
     * <ul>
     *   <li>If the attribute collection is {@code null} or empty, the attribute
     *       part (including the leading space) is omitted.</li>
     *   <li>If the locator is {@code null}, a {@link NullPointerException} is
     *       thrown when trying to read its line/column numbers.</li>
     *   <li>Any exception thrown by the underlying {@link Attributes}
     *       implementation (e.g. {@code getLength()}, {@code getLocalName(int)},
     *       {@code getValue(int)}) is allowed to propagate.</li>
     * </ul>
     */
//     @Override
//     public String toString() {
//         StringBuilder sb = new StringBuilder();
//         sb.append("StartEvent(").append(qName);
//         // Append attributes if present and non‑empty
//         if (atts != null) {
//             // may throw – let it propagate
//             int len = atts.getLength();
//             if (len > 0) {
//                 sb.append(' ');
//                 for (int i = 0; i < len; i++) {
//                     // These calls may also throw; we deliberately let the exception bubble up
//                     String name = atts.getLocalName(i);
//                     String value = atts.getValue(i);
//                     sb.append(name).append("=\"").append(value).append('"');
//                     if (i < len - 1) {
//                         sb.append(' ');
//                     }
//                 }
//             }
//         }
//         sb.append(")  [");
//         // The superclass stores the locator (may be null).  Access it via the
//         // protected getter defined in SaxEvent.
//         // may be null
//         Locator loc = getLocator();
//         // According to the test contract a null locator should cause NPE.
//         sb.append(loc.getLineNumber()).append(',').append(loc.getColumnNumber());
//         sb.append(']');
//         return sb.toString();
//     }
}