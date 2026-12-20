package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SaxEvent_getLocalName_1_SBTest {

    @Test
    public void testGetLocalName() throws Exception {
        // ----- normal (non‑null) local name -----
        SaxEvent event = new SaxEvent();

        // Use reflection to set the package‑private / private field 'localName'
        Field localNameField = SaxEvent.class.getDeclaredField("localName");
        localNameField.setAccessible(true);
        localNameField.set(event, "myElement");

        assertEquals("myElement", event.getLocalName());

        // ----- null local name -----
        SaxEvent nullEvent = new SaxEvent();
        localNameField.set(nullEvent, null);

        assertNull(nullEvent.getLocalName());
    }
}
