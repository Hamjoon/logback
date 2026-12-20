package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.xml.sax.Locator;

/**
 * Fixed test for {@link SaxEvent#getLocalName()}.
 *
 * The original test failed because {@link SaxEvent} does not have a no‑arg
 * constructor; it requires four arguments (String, String, String, Locator).
 * This version supplies suitable dummy arguments (nulls) and then uses
 * reflection to manipulate the package‑private {@code localName} field.
 */
public class SaxEvent_getLocalName_1_SBTest {

    @Test
    public void testGetLocalName() throws Exception {
        // ----- normal (non‑null) local name -----
        // Construct SaxEvent with dummy values (nulls are acceptable for the test)
        SaxEvent event = new SaxEvent(null, null, null, (Locator) null);

        // Use reflection to set the package‑private / private field 'localName'
        Field localNameField = SaxEvent.class.getDeclaredField("localName");
        localNameField.setAccessible(true);
        localNameField.set(event, "myElement");

        assertEquals("myElement", event.getLocalName());

        // ----- null local name -----
        SaxEvent nullEvent = new SaxEvent(null, null, null, (Locator) null);
        localNameField.set(nullEvent, null);

        assertNull(nullEvent.getLocalName());
    }
}
