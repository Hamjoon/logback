package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getLocalName_1_STest {

    @Test
    public void testGetLocalName() {
        // Event with a non‑null local name
        SaxEvent event = new SaxEvent(SaxEvent.START_ELEMENT, "elem", null, "myLocal", null);
        assertEquals("myLocal", event.getLocalName());

        // Event with a null local name
        SaxEvent eventNull = new SaxEvent(SaxEvent.START_ELEMENT, "elem", null, null, null);
        assertNull(eventNull.getLocalName());
    }
}
