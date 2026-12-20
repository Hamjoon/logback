package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class Model_mirror_3_SBTest {

    @Test
    public void testMirror() throws Exception {
        // create source and target Model instances
        Model source = new Model();
        Model target = new Model();

        // set source fields via reflection
        setField(source, "tag", "testTag");
        setField(source, "bodyText", "some body text");
        setField(source, "lineNumber", 42);

        // invoke the protected mirror method (accessible because test is in same package)
        target.mirror(source);

        // verify that target fields now match source fields
        assertEquals("testTag", getField(target, "tag"));
        assertEquals("some body text", getField(target, "bodyText"));
        // cast the returned Object to Integer before comparing with the expected int value
        assertEquals(42, ((Integer) getField(target, "lineNumber")).intValue());
    }

    // Helper to set a field value via reflection
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    // Helper to get a field value via reflection
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object obj, String fieldName) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(obj);
    }
}
