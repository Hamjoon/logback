package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_toString_24_SBTest {

    @Test
    public void testToString() {
        // Create a ContextBase without a name and verify toString returns null
        ContextBase context = new ContextBase();
        assertNull("toString() should return null when name is not set", context.toString());

        // Set a name and verify toString returns the same value
        String expectedName = "myTestContext";
        context.setName(expectedName);
        assertEquals("toString() should return the context name", expectedName, context.toString());
    }
}
