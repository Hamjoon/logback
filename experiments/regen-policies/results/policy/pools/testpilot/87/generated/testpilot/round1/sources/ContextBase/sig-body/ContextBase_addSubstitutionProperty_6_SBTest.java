package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_addSubstitutionProperty_6_SBTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act & Assert: normal key/value with surrounding spaces should be trimmed
        context.addSubstitutionProperty("myKey", "  myValue  ");
        assertEquals("myValue", context.propertyMap.get("myKey"));
        assertEquals(1, context.propertyMap.size());

        // Act & Assert: null key should be ignored (no entry added, map size unchanged)
        context.addSubstitutionProperty(null, "someValue");
        assertEquals(1, context.propertyMap.size());
        assertFalse(context.propertyMap.containsKey(null));

        // Act & Assert: null value should be ignored (no entry added, map size unchanged)
        context.addSubstitutionProperty("anotherKey", null);
        assertEquals(1, context.propertyMap.size());
        assertFalse(context.propertyMap.containsKey("anotherKey"));

        // Act & Assert: adding a second valid entry works alongside the first
        context.addSubstitutionProperty("secondKey", "secondValue");
        assertEquals("secondValue", context.propertyMap.get("secondKey"));
        assertEquals(2, context.propertyMap.size());
    }
}
