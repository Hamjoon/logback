package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_toString_24_SBTest {

    @Test
    public void testToString() {
        // Create a ContextBase instance and verify the default toString (null name)
        ContextBase defaultContext = new ContextBase();
        assertNull("Default context name should be null", defaultContext.getName());
        assertNull("toString() should return null when name is not set", defaultContext.toString());

        // Set a non‑null name and verify that toString returns it
        ContextBase namedContext = new ContextBase();
        String expectedName = "myTestContext";
        namedContext.setName(expectedName);
        assertEquals("toString() should return the context name", expectedName, namedContext.toString());

        // Change the name to an empty string and verify again
        namedContext.setName("");
        assertEquals("toString() should return the empty string when name is set to empty", "", namedContext.toString());
    }
}
