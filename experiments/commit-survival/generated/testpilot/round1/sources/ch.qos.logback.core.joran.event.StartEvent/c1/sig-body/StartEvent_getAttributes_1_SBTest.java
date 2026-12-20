package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.Attributes;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import static org.junit.Assert.*;

public class StartEvent_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() {
        // Arrange: create an element path and a set of attributes
        ElementPath elementPath = new ElementPath();
        elementPath.addElement("root");

        Attributes attrs = new Attributes();
        attrs.addAttribute("name", "value");

        // Act: create the StartEvent with the above data
        StartEvent event = new StartEvent(elementPath, attrs);

        // Assert: the returned Attributes object is the same instance
        assertSame("StartEvent should return the same Attributes instance that was supplied",
                attrs, event.getAttributes());

        // Additionally, verify that the attribute content is preserved
        assertEquals("Attribute value should be preserved",
                "value", event.getAttributes().getValue("name"));
    }
}
