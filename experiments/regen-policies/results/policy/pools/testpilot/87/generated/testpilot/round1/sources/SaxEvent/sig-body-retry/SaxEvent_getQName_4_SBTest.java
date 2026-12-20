package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SaxEvent#getQName()}.
 *
 * The test verifies that the method returns the value stored in the
 * private {@code qName} field. It also checks the default state (null)
 * before any value is assigned.
 */
public class SaxEvent_getQName_4_SBTest {

    @Test
    public void testGetQName() throws Exception {
        // SaxEvent does not have a no‑arg constructor; use the available one.
        // Passing nulls is acceptable for this test because we only care about the qName field.
        SaxEvent event = new SaxEvent(null, null, null, null);

        // By default the qName field should be null.
        assertNull("QName should be null before it is set", event.getQName());

        // Use reflection to set the private qName field to a known value.
        Field qNameField = SaxEvent.class.getDeclaredField("qName");
        qNameField.setAccessible(true);
        String expected = "myElement";
        qNameField.set(event, expected);

        // Verify that getQName() returns the value we injected.
        assertEquals("QName should match the value set via reflection", expected, event.getQName());
    }
}
