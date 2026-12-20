// Use this package and copy the imports your test needs.
package ch.qos.logback.core.joran.event;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.helpers.AttributesImpl;

// ch.qos.logback.core.joran.event.SaxEvent
// public String getQName()
// public String getQName() {
//         return qName;
//     }
public class SaxEvent_getQName_4_SBTest {

    @Test
    public void testGetQName() {
        // Prepare a minimal Attributes object (empty is fine for this test)
        AttributesImpl attrs = new AttributesImpl();

        // Create a SaxEvent with a non‑null qName and verify it is returned correctly
        SaxEvent event = new SaxEvent(SaxEvent.START_ELEMENT, "elem", "elem", attrs, null);
        assertEquals("elem", event.getQName());

        // Create a SaxEvent with a null qName and verify that getQName() returns null
        SaxEvent nullEvent = new SaxEvent(SaxEvent.START_ELEMENT, "elem", null, attrs, null);
        assertNull(nullEvent.getQName());
    }
}
