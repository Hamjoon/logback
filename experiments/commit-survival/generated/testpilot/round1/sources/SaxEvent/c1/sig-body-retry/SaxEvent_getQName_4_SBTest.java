package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Test for {@link SaxEvent#getQName()}.
 *
 * The original test used {@code SaxEvent.START_ELEMENT}, but the current
 * version of {@code SaxEvent} does not expose such a constant. The actual
 * value of the {@code type} argument is irrelevant for the behaviour of
 * {@code getQName()}, therefore we simply pass a dummy integer (0) to the
 * constructor.
 */
public class SaxEvent_getQName_4_SBTest {

    @Test
    public void testGetQName() {
        // Prepare a minimal Attributes object (empty is fine for this test)
        AttributesImpl attrs = new AttributesImpl();

        // Create a SaxEvent with a non‑null qName and verify it is returned correctly
        SaxEvent event = new SaxEvent(0, "elem", "elem", attrs, null);
        assertEquals("elem", event.getQName());

        // Create a SaxEvent with a null qName and verify that getQName() returns null
        SaxEvent nullEvent = new SaxEvent(0, "elem", null, attrs, null);
        assertNull(nullEvent.getQName());
    }
}
