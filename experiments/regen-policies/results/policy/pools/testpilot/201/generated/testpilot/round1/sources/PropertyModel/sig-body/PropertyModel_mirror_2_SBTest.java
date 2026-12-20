package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link PropertyModel}.
 * The test creates a source {@code PropertyModel}, populates its fields,
 * invokes {@code mirror} on a target instance and then verifies that all
 * mutable state has been copied correctly.
 */
public class PropertyModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        PropertyModel source = new PropertyModel();
        // use reflection to set the fields that are not publicly mutable
        setField(source, "value", "someValue");
        setField(source, "scopeStr", "context");
        setField(source, "file", "conf/logback.xml");
        setField(source, "resource", "classpath:logback-test.xml");

        PropertyModel target = new PropertyModel();

        // ----- act -----------------------------------------------------------
        // mirror is protected, but we are in the same package, so we can call it directly
        target.mirror(source);

        // ----- assert ---------------------------------------------------------
        assertEquals("someValue", getField(target, "value"));
        assertEquals("context", getField(target, "scopeStr"));
        assertEquals("conf/logback.xml", getField(target, "file"));
        assertEquals("classpath:logback-test.xml", getField(target, "resource"));
    }

    // -----------------------------------------------------------------------
    // Helper methods to read/write private fields via reflection
    // -----------------------------------------------------------------------
    private static void setField(Object obj, String name, Object value) throws Exception {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(obj, value);
    }

    private static Object getField(Object obj, String name) throws Exception {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(obj);
    }
}
