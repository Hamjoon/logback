package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_equals_12_STest {

    @Test
    public void testEquals() throws Exception {
        // Helper to set private fields via reflection
        java.util.function.BiConsumer<Object, String> setName = (obj, name) -> {
            try {
                Field f = obj.getClass().getDeclaredField("name");
                f.setAccessible(true);
                f.set(obj, name);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        java.util.function.BiConsumer<Object, String> setValue = (obj, value) -> {
            try {
                Field f = obj.getClass().getDeclaredField("value");
                f.setAccessible(true);
                f.set(obj, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Instance with name="foo", value="bar"
        PropertyModel p1 = new PropertyModel();
        setName.accept(p1, "foo");
        setValue.accept(p1, "bar");

        // Another instance with same state
        PropertyModel p2 = new PropertyModel();
        setName.accept(p2, "foo");
        setValue.accept(p2, "bar");

        // Different name
        PropertyModel pDiffName = new PropertyModel();
        setName.accept(pDiffName, "baz");
        setValue.accept(pDiffName, "bar");

        // Different value
        PropertyModel pDiffValue = new PropertyModel();
        setName.accept(pDiffValue, "foo");
        setValue.accept(pDiffValue, "baz");

        // Reflexive
        assertTrue(p1.equals(p1));

        // Symmetric & consistent for equal objects
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // Null comparison
        assertFalse(p1.equals(null));

        // Different class comparison
        assertFalse(p1.equals("some string"));

        // Different name
        assertFalse(p1.equals(pDiffName));

        // Different value
        assertFalse(p1.equals(pDiffValue));
    }
}
