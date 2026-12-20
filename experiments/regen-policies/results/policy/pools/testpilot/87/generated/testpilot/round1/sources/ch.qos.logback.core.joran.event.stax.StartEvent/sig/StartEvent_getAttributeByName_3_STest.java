package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class StartEvent_getAttributeByName_3_STest {

    @Test
    public void testGetAttributeByName() {
        // Prepare a map of attributes
        Map<String, String> attributeMap = new HashMap<>();
        attributeMap.put("first", "one");
        attributeMap.put("second", "two");
        attributeMap.put("empty", "");

        // Create a StartEvent instance – the concrete values of elementPath,
        // localName and qName are not relevant for this test.
        StartEvent event = new StartEvent(new ElementPath(), "local", "qName", attributeMap);

        // Existing attributes must be returned correctly
        assertEquals("one", event.getAttributeByName("first"));
        assertEquals("two", event.getAttributeByName("second"));
        assertEquals("", event.getAttributeByName("empty"));

        // A non‑existent attribute should yield null
        assertNull(event.getAttributeByName("nonexistent"));
    }
}
