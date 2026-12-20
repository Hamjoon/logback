package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests for {@link Model#mirror(Model)}.
 *
 * The test creates a source {@link Model} with a name, a value and a child model,
 * mirrors it into a target {@link Model} and then verifies that all mutable
 * state has been copied correctly while remaining independent.
 *
 * The {@link Model} class in the current Logback version does not expose public
 * setters/getters for its mutable state.  Therefore this test uses reflection
 * to manipulate and inspect the internal fields.  The reflective approach keeps
 * the test independent of the exact public API while still exercising the
 * {@code mirror} implementation.
 */
public class Model_mirror_3_STest {

    /** Helper to set a private field via reflection. */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = Model.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to get a private field via reflection. */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) throws Exception {
        Field f = Model.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /** Helper to invoke the protected {@code mirror} method via reflection. */
    private static void invokeMirror(Model target, Model source) throws Exception {
        Method m = Model.class.getDeclaredMethod("mirror", Model.class);
        m.setAccessible(true);
        m.invoke(target, source);
    }

    @Test
    public void testMirror() throws Exception {
        // ----- build source model -------------------------------------------------
        Model source = new Model();
        setField(source, "name", "sourceName");
        setField(source, "value", "sourceValue");

        Model child = new Model();
        setField(child, "name", "childName");
        setField(child, "value", "childValue");

        // add child to source's children list
        List<Model> sourceChildren = getField(source, "children");
        sourceChildren.add(child);

        // ----- mirror into a fresh target model ----------------------------------
        Model target = new Model();
        // mirror is protected; we call it via reflection
        invokeMirror(target, source);

        // ----- verify simple properties -------------------------------------------
        assertEquals("sourceName", getField(target, "name"));
        assertEquals("sourceValue", getField(target, "value"));

        // ----- verify children have been copied (deep copy) -----------------------
        List<Model> targetChildren = getField(target, "children");

        // same number of children
        assertEquals(sourceChildren.size(), targetChildren.size());

        // the list objects themselves must be different (deep copy)
        assertNotSame(sourceChildren, targetChildren);

        // each child must be a different instance but with equal state
        Model sourceChild = sourceChildren.get(0);
        Model targetChild = targetChildren.get(0);
        assertNotSame(sourceChild, targetChild);
        assertEquals(getField(sourceChild, "name"), getField(targetChild, "name"));
        assertEquals(getField(sourceChild, "value"), getField(targetChild, "value"));

        // ----- ensure independence after mirroring --------------------------------
        // modify source after mirroring
        setField(source, "name", "modifiedSourceName");
        setField(source, "value", "modifiedSourceValue");
        setField(sourceChild, "name", "modifiedChildName");
        setField(sourceChild, "value", "modifiedChildValue");

        // target must retain the original mirrored state
        assertEquals("sourceName", getField(target, "name"));
        assertEquals("sourceValue", getField(target, "value"));
        assertEquals("childName", getField(targetChild, "name"));
        assertEquals("childValue", getField(targetChild, "value"));
    }
}
