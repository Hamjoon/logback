package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class StaxEvent_getName_1_SBTest {

    @Test
    public void testGetName() throws Exception {
        // StaxEvent does not have a no‑arg constructor; use the (String, Location) one.
        // Passing null for both arguments is sufficient for this test because we only
        // care about the 'name' field which is initially null.
        StaxEvent event = new StaxEvent(null, null);

        // By default the name field should be null.
        assertNull("Name should be null before it is set", event.getName());

        // Use reflection to set the private (or package‑private) 'name' field.
        Field nameField = StaxEvent.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String expectedName = "sampleEvent";
        nameField.set(event, expectedName);

        // Verify that getName() returns the value we injected.
        assertEquals("getName() should return the name that was set", expectedName, event.getName());
    }
}
