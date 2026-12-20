package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class StaxEvent_getName_1_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Create an instance using the no‑arg constructor.
        StaxEvent event = new StaxEvent();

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
