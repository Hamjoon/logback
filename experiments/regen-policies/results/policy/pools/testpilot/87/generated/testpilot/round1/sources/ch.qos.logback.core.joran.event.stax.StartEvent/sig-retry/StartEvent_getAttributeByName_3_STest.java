package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.xml.namespace.QName;

import static org.junit.Assert.*;

public class StartEvent_getAttributeByName_3_STest {

    @Test
    public void testGetAttributeByName() {
        // Prepare a map of attributes
        Map<String, String> attributeMap = new HashMap<>();
        attributeMap.put("first", "one");
        attributeMap.put("second", "two");
        attributeMap.put("empty", "");

        // Convert the map into the Iterator<Attribute> expected by StartEvent
        List<Attribute> attrList = new ArrayList<>();
        for (Map.Entry<String, String> e : attributeMap.entrySet()) {
            // Attribute in Logback expects a QName for the name
            attrList.add(new Attribute(new QName(e.getKey()), e.getValue()));
        }
        Iterator<Attribute> attrIterator = attrList.iterator();

        // Create a StartEvent instance – the concrete values of elementPath,
        // localName and qName are not relevant for this test.
        StartEvent event = new StartEvent(new ElementPath(), "local", "qName", attrIterator);

        // Existing attributes must be returned correctly
        assertEquals("one", event.getAttributeByName("first"));
        assertEquals("two", event.getAttributeByName("second"));
        assertEquals("", event.getAttributeByName("empty"));

        // A non‑existent attribute should yield null
        assertNull(event.getAttributeByName("nonexistent"));
    }
}
