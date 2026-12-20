package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_toString_24_SBTest {

    @Test
    public void testToString() {
        // 1. Default context – name not set
        ContextBase defaultContext = new ContextBase();
        assertNull("Default context name should be null", defaultContext.getName());
        assertNull("toString() should return null when name is not set", defaultContext.toString());

        // 2. Context with a non‑null name
        ContextBase namedContext = new ContextBase();
        String expectedName = "myTestContext";
        namedContext.setName(expectedName);
        assertEquals("toString() should return the context name", expectedName, namedContext.toString());

        // 3. Context with an empty string name (use a fresh instance because name is immutable after being set)
        ContextBase emptyNameContext = new ContextBase();
        emptyNameContext.setName("");
        assertEquals("toString() should return the empty string when name is set to empty", "", emptyNameContext.toString());
    }
}
