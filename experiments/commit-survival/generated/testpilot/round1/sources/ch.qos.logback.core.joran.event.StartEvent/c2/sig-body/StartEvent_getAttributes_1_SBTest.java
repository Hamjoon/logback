package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Attributes;
import org.junit.Test;

import static org.junit.Assert.*;

public class StartEvent_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() {
        // Arrange: create a simple element path and a set of attributes
        ElementPath elementPath = new ElementPath();
        Attributes attrs = new Attributes();
        attrs.addAttribute("sampleKey", "sampleValue");

        // Act: construct the StartEvent with the above data
        StartEvent event = new StartEvent(elementPath, attrs);

        // Assert: the returned Attributes object is the same instance
        assertSame("StartEvent#getAttributes should return the same Attributes instance supplied to the constructor",
                attrs, event.getAttributes());

        // Additionally verify that the attribute data is intact
        assertEquals("sampleValue", event.getAttributes().getValue("sampleKey"));
    }
}
