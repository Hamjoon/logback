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
        // Create an instance using the public no‑arg constructor (if present).
        // If the class does not expose a public constructor, reflection will still
        // allow us to instantiate it because the test runs in the same package.
        SaxEvent event = new SaxEvent();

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
