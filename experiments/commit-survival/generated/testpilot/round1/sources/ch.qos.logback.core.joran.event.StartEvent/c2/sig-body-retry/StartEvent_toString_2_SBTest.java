package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

public class StartEvent_toString_2_SBTest {

    @Test
    public void testToString() {
        // Arrange
        String qName = "testElement";

        // Mock Attributes with two entries
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getLength()).thenReturn(2);
        Mockito.when(attributes.getLocalName(0)).thenReturn("attr1");
        Mockito.when(attributes.getValue(0)).thenReturn("value1");
        Mockito.when(attributes.getLocalName(1)).thenReturn("attr2");
        Mockito.when(attributes.getValue(1)).thenReturn("value2");

        // Mock Locator
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(10);
        Mockito.when(locator.getColumnNumber()).thenReturn(20);

        // ElementPath can be null for this test (it is not used in toString)
        ElementPath elementPath = null;

        // Act
        // The StartEvent constructor expects: (ElementPath, namespaceURI, localName, qName, Attributes, Locator)
        StartEvent event = new StartEvent(elementPath, "", "", qName, attributes, locator);
        String actual = event.toString();

        // Assert
        String expected = "StartEvent(testElement attr1=\"value1\" attr2=\"value2\")  [10,20]";
        assertEquals(expected, actual);
    }
}
