package ch.qos.logback.core.status;

import org.junit.Test;

import static org.junit.Assert.*;

public class StatusBase_remove_4_STest {

    /**
     * Helper method to create a simple {@link StatusBase} instance.
     *
     * @param level   the status level (e.g. {@link Status#ERROR})
     * @param message the status message
     * @return a concrete {@link StatusBase} instance
     */
    private static StatusBase createStatus(int level, String message) {
        // The origin can be {@code null} for the purpose of this test.
        return new StatusBase(level, message, null) {
            // No additional behaviour required.
        };
    }

    @Test
    public void testRemove() {
        // ----- set‑up a root StatusBase -----
        StatusBase root = createStatus(Status.INFO, "root");

        // ----- add two direct children -----
        StatusBase child1 = createStatus(Status.ERROR, "child1");
        StatusBase child2 = createStatus(Status.WARN, "child2");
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
        StatusBase subParent = createStatus(Status.INFO, "subParent");
        StatusBase subChild = createStatus(Status.INFO, "subChild");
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
        StatusBase notPresent = createStatus(Status.DEBUG, "notPresent");
        assertFalse("Removing a non‑existent status must return false", root.remove(notPresent));
    }
}
