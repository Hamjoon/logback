package ch.qos.logback.core.status;

import ch.qos.logback.core.status.BasicStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusBase_remove_4_STest {

    @Test
    public void testRemove() {
        // ----- set‑up a root StatusBase -----
        StatusBase root = new StatusBase() {};

        // ----- add two direct children -----
        BasicStatus child1 = new BasicStatus(Status.ERROR, "child1");
        BasicStatus child2 = new BasicStatus(Status.WARN, "child2");
        root.add(child1);
        root.add(child2);

        // verify they are present
        assertTrue(root.getCopyOfStatusList().contains(child1));
        assertTrue(root.getCopyOfStatusList().contains(child2));

        // ----- remove a direct child -----
        boolean removedDirect = root.remove(child1);
        assertTrue("Direct child should be removed", removedDirect);
        assertFalse(root.getCopyOfStatusList().contains(child1));
        assertTrue(root.getCopyOfStatusList().contains(child2));

        // ----- set‑up a nested child structure -----
        StatusBase subParent = new StatusBase() {};
        BasicStatus subChild = new BasicStatus(Status.INFO, "subChild");
        subParent.add(subChild);
        root.add(subParent);

        // sanity checks
        assertTrue(root.getCopyOfStatusList().contains(subParent));
        assertTrue(subParent.getCopyOfStatusList().contains(subChild));

        // ----- remove a nested child via the root -----
        boolean removedNested = root.remove(subChild);
        assertTrue("Nested child should be removed", removedNested);
        assertFalse(subParent.getCopyOfStatusList().contains(subChild));

        // ----- attempt to remove a status that is not present -----
        BasicStatus notPresent = new BasicStatus(Status.DEBUG, "notPresent");
        assertFalse("Removing a non‑existent status must return false", root.remove(notPresent));
    }
}
