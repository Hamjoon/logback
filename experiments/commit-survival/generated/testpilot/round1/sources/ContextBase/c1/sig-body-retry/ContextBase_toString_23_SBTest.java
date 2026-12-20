package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_toString_23_SBTest {

    @Test
    public void testToStringWhenNameIsNotSet() {
        // ContextBase without a name should return null from toString()
        ContextBase ctx = new ContextBase();
        assertNull("toString() should return null when name is not set", ctx.toString());
    }

    @Test
    public void testToStringAfterSettingNameOnce() {
        // Set a name once and verify that toString() returns that name
        ContextBase ctx = new ContextBase();
        String expectedName = "myTestContext";
        ctx.setName(expectedName);
        assertEquals("toString() should return the context name", expectedName, ctx.toString());
    }

    @Test
    public void testToStringAfterSettingAnotherNameOnNewInstance() {
        // A new ContextBase instance can have a different name; verify toString() reflects it
        ContextBase ctx = new ContextBase();
        String newName = "anotherContext";
        ctx.setName(newName);
        assertEquals("toString() should reflect the updated context name", newName, ctx.toString());
    }
}
