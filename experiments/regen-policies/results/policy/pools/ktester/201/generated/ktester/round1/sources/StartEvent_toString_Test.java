package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.ElementPath;

@ExtendWith(MockitoExtension.class)
class StartEvent_toString_Test {

    private static final String QNAME = "myElement";

    @Mock
    private Locator locatorMock;

    private AttributesImpl emptyAttributes;

    private AttributesImpl singleAttrAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // configure mock locator
        when(locatorMock.getLineNumber()).thenReturn(10);
        when(locatorMock.getColumnNumber()).thenReturn(20);
        // empty attribute list
        emptyAttributes = new AttributesImpl();
        // attribute list with a single attribute: attr1="value1"
        singleAttrAttributes = new AttributesImpl();
        // uri, localName, qName, type, value
        singleAttrAttributes.addAttribute("", "attr1", "attr1", "CDATA", "value1");
    }

    @Test
    void toString_withNoAttributes_returnsExpectedString() {
        // given
        StartEvent event = new StartEvent(new ElementPath(), "", "", QNAME, emptyAttributes, locatorMock);
        // when
        String result = event.toString();
        // then
        String expected = "StartEvent(" + QNAME + ")  [10,20]";
        assertEquals(expected, result);
    }

    @Test
    void toString_withSingleAttribute_returnsExpectedString() {
        // given
        StartEvent event = new StartEvent(new ElementPath(), "", "", QNAME, singleAttrAttributes, locatorMock);
        // when
        String result = event.toString();
        // then
        String expected = "StartEvent(" + QNAME + " attr1=\"value1\")  [10,20]";
        assertEquals(expected, result);
    }

    @Test
    void toString_nullLocator_throwsNullPointerException() {
        // given: a StartEvent with a null locator
        StartEvent event = new StartEvent(new ElementPath(), "", "", QNAME, emptyAttributes, null);
        // when/then
        assertThrows(NullPointerException.class, event::toString);
    }
}
