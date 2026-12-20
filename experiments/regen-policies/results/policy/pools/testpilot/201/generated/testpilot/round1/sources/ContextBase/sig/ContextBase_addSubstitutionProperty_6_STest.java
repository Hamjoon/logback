package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_addSubstitutionProperty_6_STest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Pre‑condition: the property should not exist yet
        assertNull("Property should be null before being added", context.getProperty("myKey"));

        // Act: add a substitution property
        context.addSubstitutionProperty("myKey", "myValue");

        // Assert: the property is now available via getProperty
        assertEquals("myValue", context.getProperty("myKey"));

        // Act: add another property with a different key
        context.addSubstitutionProperty("anotherKey", "anotherValue");

        // Assert: both properties are present
        assertEquals("myValue", context.getProperty("myKey"));
        assertEquals("anotherValue", context.getProperty("anotherKey"));

        // Act: overwrite an existing key
        context.addSubstitutionProperty("myKey", "newValue");

        // Assert: the value for the key has been updated
        assertEquals("newValue", context.getProperty("myKey"));
    }
}
