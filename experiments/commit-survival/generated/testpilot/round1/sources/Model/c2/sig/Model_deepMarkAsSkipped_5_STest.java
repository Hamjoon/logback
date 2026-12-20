package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_deepMarkAsSkipped_5_STest {

    @Test
    public void testDeepMarkAsSkipped() {
        // create a hierarchy: root -> child -> grandChild
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        // build the tree
        root.addChild(child);
        child.addChild(grandChild);

        // pre‑condition: none of the nodes are marked as skipped
        assertFalse(root.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(grandChild.isSkipped());

        // invoke the method under test
        root.deepMarkAsSkipped();

        // post‑condition: the whole hierarchy must be marked as skipped
        assertTrue("Root should be marked as skipped", root.isSkipped());
        assertTrue("Child should be marked as skipped", child.isSkipped());
        assertTrue("Grand‑child should be marked as skipped", grandChild.isSkipped());
    }
}
