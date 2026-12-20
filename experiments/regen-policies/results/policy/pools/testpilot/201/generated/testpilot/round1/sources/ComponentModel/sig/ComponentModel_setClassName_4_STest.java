package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ComponentModel#setClassName(String)}.
 */
public class ComponentModel_setClassName_4_STest {

    @Test
    public void testSetClassName() {
        // Arrange: create a fresh ComponentModel instance
        ComponentModel component = new ComponentModel();

        // Act & Assert: set a normal class name and verify it is stored correctly
        String className = "ch.qos.logback.core.Appender";
        component.setClassName(className);
        assertEquals("The class name should be stored exactly as set", className, component.getClassName());

        // Act & Assert: set an empty string and verify it is stored
        component.setClassName("");
        assertEquals("Empty string should be stored as class name", "", component.getClassName());

        // Act & Assert: set null and verify the getter returns null (or empty, depending on implementation)
        component.setClassName(null);
        assertNull("Null class name should be reflected by the getter", component.getClassName());
    }
}
