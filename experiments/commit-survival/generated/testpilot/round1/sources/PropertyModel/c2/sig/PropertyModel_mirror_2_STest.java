package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // arrange – source model with known state
        PropertyModel source = new PropertyModel();
        setField(source, "name", "myProp");
        setField(source, "value", "myValue");
        setField(source, "scope", "context");

        // arrange – target model with different initial state
        PropertyModel target = new PropertyModel();
        setField(target, "name", "other");
        setField(target, "value", "otherValue");
        setField(target, "scope", "system");

        // act – copy state from source into target
        target.mirror(source);

        // assert – all relevant fields have been mirrored
        assertEquals("myProp", getField(target, "name"));
        assertEquals("myValue", getField(target, "value"));
        assertEquals("context", getField(target, "scope"));
    }

    // -----------------------------------------------------------------------
    // Helper methods that use reflection to read/write private fields of
    // PropertyModel. This keeps the test independent of the actual accessor
    // names while still verifying the internal state after mirroring.
    // -----------------------------------------------------------------------
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    private static Object getField(Object obj, String fieldName) throws Exception {
        java.lang.reflect.Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }
}
