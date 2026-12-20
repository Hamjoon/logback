package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link ComponentModel#toString()}.
 */
public class ComponentModel_toString_5_STest {

    /**
     * Helper that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testToString() throws Exception {
        // Arrange: create a ComponentModel and populate a few fields that are
        // known to be part of the string representation.
        ComponentModel component = new ComponentModel();

        // The ComponentModel class in this version does not expose public
        // setters for the fields, so we set them via reflection.
        setField(component, "name", "myAppender");
        setField(component, "clazz", "ch.qos.logback.core.ConsoleAppender");

        // Act: obtain the string representation.
        String result = component.toString();

        // Assert: the result should be non‑null and contain the values we set.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the component name and class",
                result,
                Matchers.allOf(
                        Matchers.containsString("myAppender"),
                        Matchers.containsString("ch.qos.logback.core.ConsoleAppender")
                ));
    }
}
