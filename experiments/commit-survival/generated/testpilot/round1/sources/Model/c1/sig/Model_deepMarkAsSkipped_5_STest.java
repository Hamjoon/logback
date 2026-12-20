package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_deepMarkAsSkipped_5_STest {

    @Test
    public void testDeepMarkAsSkipped() {
        // create a simple hierarchy: root -> child -> grandChild
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        // build the tree
        root.addChild(child);
        child.addChild(grandChild);

        // pre‑condition: nothing is marked as skipped yet
        assertFalse("root should not be skipped before deepMarkAsSkipped()", root.isSkipped());
        assertFalse("child should not be skipped before deepMarkAsSkipped()", child.isSkipped());
        assertFalse("grandChild should not be skipped before deepMarkAsSkipped()", grandChild.isSkipped());

        // exercise the method under test
        root.deepMarkAsSkipped();

        // post‑condition: the flag must be true for the whole subtree
        assertTrue("root must be marked as skipped", root.isSkipped());
        assertTrue("child must be marked as skipped", child.isSkipped());
        assertTrue("grandChild must be marked as skipped", grandChild.isSkipped());
    }
}
