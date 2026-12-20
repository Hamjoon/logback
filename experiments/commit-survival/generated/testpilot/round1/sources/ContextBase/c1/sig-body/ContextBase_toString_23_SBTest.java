package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_toString_23_SBTest {

    @Test
    public void testToString() {
        // Create a ContextBase instance with no name set – toString should return null
        ContextBase ctx = new ContextBase();
        assertNull("toString() should return null when name is not set", ctx.toString());

        // Set a name and verify that toString returns the same value
        String expectedName = "myTestContext";
        ctx.setName(expectedName);
        assertEquals("toString() should return the context name", expectedName, ctx.toString());

        // Change the name again and verify that toString reflects the new value
        String newName = "anotherContext";
        ctx.setName(newName);
        assertEquals("toString() should reflect the updated context name", newName, ctx.toString());
    }
}
