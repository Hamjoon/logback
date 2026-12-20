package ch.qos.logback.core.model;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Model_mirror_3_STest {

    /**
     * Helper that sets a field via reflection, ignoring visibility.
     */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    /**
     * Helper that reads a field via reflection, ignoring visibility.
     */
    private static Object getField(Object obj, String fieldName) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testMirror() throws Exception {
        // -----------------------------------------------------------------
        // Build the source model using reflection (the public API does not expose setters)
        // -----------------------------------------------------------------
        Model source = new Model();

        setField(source, "name", "sourceName");
        setField(source, "value", "sourceValue");
        setField(source, "inError", true);
        setField(source, "errorMsg", "sourceError");

        // create a child for the source model
        Model sourceChild = new Model();
        setField(sourceChild, "name", "childName");
        setField(sourceChild, "value", "childValue");
        setField(sourceChild, "inError", false);
        setField(sourceChild, "errorMsg", null);

        // ensure the children list exists and add the child
        List<Model> sourceChildren = (List<Model>) getField(source, "children");
        if (sourceChildren == null) {
            sourceChildren = new ArrayList<>();
            setField(source, "children", sourceChildren);
        }
        sourceChildren.add(sourceChild);

        // -----------------------------------------------------------------
        // Build the target model with a different initial state
        // -----------------------------------------------------------------
        Model target = new Model();

        setField(target, "name", "targetName");
        setField(target, "value", "targetValue");
        setField(target, "inError", false);
        setField(target, "errorMsg", null);

        // make sure target also has its own children list (empty)
        List<Model> targetChildren = (List<Model>) getField(target, "children");
        if (targetChildren == null) {
            targetChildren = new ArrayList<>();
            setField(target, "children", targetChildren);
        }

        // -----------------------------------------------------------------
        // Invoke the protected mirror method (accessible because we are in the same package)
        // -----------------------------------------------------------------
        target.mirror(source);

        // -----------------------------------------------------------------
        // Verify that simple properties have been copied
        // -----------------------------------------------------------------
        assertEquals("sourceName", getField(target, "name"));
        assertEquals("sourceValue", getField(target, "value"));
        assertEquals(true, getField(target, "inError"));
        assertEquals("sourceError", getField(target, "errorMsg"));

        // -----------------------------------------------------------------
        // Verify that children have been mirrored (shallow copy of the list)
        // -----------------------------------------------------------------
        List<Model> mirroredChildren = (List<Model>) getField(target, "children");
        assertNotNull(mirroredChildren);
        assertEquals(1, mirroredChildren.size());

        Model mirroredChild = mirroredChildren.get(0);
        assertEquals("childName", getField(mirroredChild, "name"));
        assertEquals("childValue", getField(mirroredChild, "value"));
        // The child’s error related fields should also be mirrored (default values)
        assertEquals(false, getField(mirroredChild, "inError"));
        assertNull(getField(mirroredChild, "errorMsg"));
    }
}
