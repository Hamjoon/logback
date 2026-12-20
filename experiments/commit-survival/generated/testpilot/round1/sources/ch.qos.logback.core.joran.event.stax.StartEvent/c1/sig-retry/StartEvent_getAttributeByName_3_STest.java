package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.StartElement;
import java.util.Arrays;
import java.util.Iterator;

import static org.junit.Assert.*;

public class StartEvent_getAttributeByName_3_STest {

    @Test
    public void testGetAttributeByName() {
        // ----- arrange -------------------------------------------------------
        // Mock two attributes: foo="bar" and baz="qux"
        Attribute fooAttr = Mockito.mock(Attribute.class);
        QName fooName = new QName("foo");
        Mockito.when(fooAttr.getName()).thenReturn(fooName);
        Mockito.when(fooAttr.getValue()).thenReturn("bar");

        Attribute bazAttr = Mockito.mock(Attribute.class);
        QName bazName = new QName("baz");
        Mockito.when(bazAttr.getName()).thenReturn(bazName);
        Mockito.when(bazAttr.getValue()).thenReturn("qux");

        // Mock a StartElement that returns the above attributes, a name and a location
        StartElement startElement = Mockito.mock(StartElement.class);
        Iterator<Attribute> attrIter = Arrays.asList(fooAttr, bazAttr).iterator();
        Mockito.when(startElement.getAttributes()).thenReturn(attrIter);

        // element name (required by the StartEvent constructor)
        QName elementName = new QName("testElement");
        Mockito.when(startElement.getName()).thenReturn(elementName);

        // location (required by the StartEvent constructor)
        Location location = Mockito.mock(Location.class);
        Mockito.when(startElement.getLocation()).thenReturn(location);

        // ElementPath can be instantiated with its default constructor
        ElementPath elementPath = new ElementPath();

        // Create the StartEvent under test using the constructor signature:
        // StartEvent(ElementPath, String, Iterator<Attribute>, Location)
        StartEvent startEvent = new StartEvent(
                elementPath,
                elementName.getLocalPart(),
                attrIter,
                location
        );

        // ----- act & assert ---------------------------------------------------
        // Existing attribute
        Attribute resultFoo = startEvent.getAttributeByName("foo");
        assertNotNull("Attribute 'foo' should be found", resultFoo);
        assertEquals("Attribute 'foo' should have value 'bar'", "bar", resultFoo.getValue());

        // Another existing attribute
        Attribute resultBaz = startEvent.getAttributeByName("baz");
        assertNotNull("Attribute 'baz' should be found", resultBaz);
        assertEquals("Attribute 'baz' should have value 'qux'", "qux", resultBaz.getValue());

        // Non‑existent attribute
        Attribute resultMissing = startEvent.getAttributeByName("missing");
        assertNull("Attribute 'missing' should not be found", resultMissing);
    }
}
