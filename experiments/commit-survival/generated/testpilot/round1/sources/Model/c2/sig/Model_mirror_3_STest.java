package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link Model#mirror(Model)}.
 *
 * The test creates a source {@link Model} with a name, a value and a child model,
 * mirrors it into a target {@link Model} and then verifies that all mutable
 * state has been copied correctly while remaining independent.
 */
public class Model_mirror_3_STest {

    @Test
    public void testMirror() {
        // ----- build source model -------------------------------------------------
        Model source = new Model();
        source.setName("sourceName");
        source.setValue("sourceValue");

        Model child = new Model();
        child.setName("childName");
        child.setValue("childValue");
        source.addChild(child);

        // ----- mirror into a fresh target model ----------------------------------
        Model target = new Model();
        // mirror is protected, but we are in the same package, so we can call it directly
        target.mirror(source);

        // ----- verify simple properties -------------------------------------------
        assertEquals("sourceName", target.getName());
        assertEquals("sourceValue", target.getValue());

        // ----- verify children have been copied (deep copy) -----------------------
        List<Model> sourceChildren = source.getChildren();
        List<Model> targetChildren = target.getChildren();

        // same number of children
        assertEquals(sourceChildren.size(), targetChildren.size());

        // the list objects themselves must be different (deep copy)
        assertNotSame(sourceChildren, targetChildren);

        // each child must be a different instance but with equal state
        Model sourceChild = sourceChildren.get(0);
        Model targetChild = targetChildren.get(0);
        assertNotSame(sourceChild, targetChild);
        assertEquals(sourceChild.getName(), targetChild.getName());
        assertEquals(sourceChild.getValue(), targetChild.getValue());

        // ----- ensure independence after mirroring --------------------------------
        // modify source after mirroring
        source.setName("modifiedSourceName");
        source.setValue("modifiedSourceValue");
        sourceChild.setName("modifiedChildName");
        sourceChild.setValue("modifiedChildValue");

        // target must retain the original mirrored state
        assertEquals("sourceName", target.getName());
        assertEquals("sourceValue", target.getValue());
        assertEquals("childName", targetChild.getName());
        assertEquals("childValue", targetChild.getValue());
    }
}
