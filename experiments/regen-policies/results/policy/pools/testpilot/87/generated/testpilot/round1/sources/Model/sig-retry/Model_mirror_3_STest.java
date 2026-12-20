package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the protected {@code mirror(Model)} method of {@link Model}.
 * The test uses reflection to manipulate the {@link Model} state because the
 * public API of {@link Model} does not expose setters/getters for the fields
 * that are required for the test.
 */
public class Model_mirror_3_STest {

    /**
     * Helper to set a private field on a {@link Model} instance.
     */
    private static void setField(Model model, String fieldName, Object value) throws Exception {
        Field f = Model.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(model, value);
    }

    /**
     * Helper to get a private field from a {@link Model} instance.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Model model, String fieldName) throws Exception {
        Field f = Model.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(model);
    }

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source model – populate with a few distinct properties
        Model source = new Model();
        setField(source, "name", "source-name");
        setField(source, "object", "source-object");

        Model child = new Model();
        setField(child, "name", "child-name");
        setField(child, "object", "child-object");

        // add child to source (the internal list is called "children")
        List<Model> sourceChildren = getField(source, "children");
        sourceChildren.add(child);

        // target model – initially empty
        Model target = new Model();

        // ----- act -----------------------------------------------------------
        // invoke the protected mirror method via reflection
        Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // ----- assert ---------------------------------------------------------
        // simple scalar fields must be copied
        assertEquals("source-name", getField(target, "name"));
        assertEquals("source-object", getField(target, "object"));

        // children must be mirrored (deep copy – same logical content, different instance)
        List<Model> targetChildren = getField(target, "children");
        assertEquals(1, targetChildren.size());

        Model mirroredChild = targetChildren.get(0);
        assertEquals("child-name", getField(mirroredChild, "name"));
        assertEquals("child-object", getField(mirroredChild, "object"));

        // ensure the child instance is not the same as the original (deep copy)
        assertNotSame(child, mirroredChild);
    }
}
