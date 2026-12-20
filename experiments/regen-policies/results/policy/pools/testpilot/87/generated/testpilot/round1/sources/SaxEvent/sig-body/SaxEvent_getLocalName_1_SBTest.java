package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getLocalName_1_SBTest {

    @Test
    public void testGetLocalName() {
        String expectedLocalName = "myElement";
        // type = 0 (arbitrary), namespaceURI = null, qName = null, attributes = null
        SaxEvent event = new SaxEvent(0, null, expectedLocalName, null, null);
        assertEquals(expectedLocalName, event.getLocalName());
    }
}
