package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_addSubstitutionProperty_6_SBTest {

    @Test
    public void testAddSubstitutionProperty() {
        ContextBase context = new ContextBase();

        // initially empty
        assertTrue("Property map should be empty initially", context.getCopyOfPropertyMap().isEmpty());

        // normal addition – value should be trimmed
        context.addSubstitutionProperty("myKey", "  myValue  ");
        assertEquals("myValue", context.getProperty("myKey"));
        assertEquals(1, context.getCopyOfPropertyMap().size());

        // null key – should be ignored
        context.addSubstitutionProperty(null, "someValue");
        assertEquals("Map size should remain unchanged after null key", 1, context.getCopyOfPropertyMap().size());
        assertNull("Property for null key should be null", context.getProperty(null));

        // null value – should be ignored
        context.addSubstitutionProperty("anotherKey", null);
        assertNull("Property for key with null value should be null", context.getProperty("anotherKey"));
        assertEquals("Map size should remain unchanged after null value", 1, context.getCopyOfPropertyMap().size());

        // key with spaces – key is stored as‑is, value is trimmed
        context.addSubstitutionProperty(" spacedKey ", "  spacedValue  ");
        assertEquals("spacedValue", context.getProperty(" spacedKey "));
        assertEquals(2, context.getCopyOfPropertyMap().size());
    }
}
