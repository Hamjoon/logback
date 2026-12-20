package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests the {@link Model#resetForReuse()} method.
 */
public class Model_resetForReuse_6_STest {

    @Test
    public void testResetForReuse() {
        // ------------------------------------------------------------
        // Arrange – create a model hierarchy and set a number of flags
        // ------------------------------------------------------------
        Model parent = new Model();
        Model child = new Model();

        // build a simple parent‑child relationship
        parent.addChild(child);
        child.setParent(parent);

        // set various state that resetForReuse() is expected to clear
        parent.setInError(true);
        parent.setStarted(true);
        Object payload = new Object();
        parent.setObject(payload);

        // ------------------------------------------------------------
        // Pre‑assert – make sure the model is in the expected state
        // ------------------------------------------------------------
        assertEquals("pre‑condition: parent should have one child", 1, parent.getChildren().size());
        assertSame("pre‑condition: child should be linked to parent", child, parent.getChildren().get(0));
        assertSame("pre‑condition: child's parent should be set", parent, child.getParent());
        assertTrue("pre‑condition: inError flag should be true", parent.isInError());
        assertTrue("pre‑condition: started flag should be true", parent.isStarted());
        assertSame("pre‑condition: object should be the payload", payload, parent.getObject());

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        parent.resetForReuse();

        // ------------------------------------------------------------
        // Assert – verify that all mutable state has been cleared
        // ------------------------------------------------------------
        List<Model> childrenAfterReset = parent.getChildren();
        assertTrue("Children list must be empty after reset", childrenAfterReset.isEmpty());

        // resetForReuse() also clears the parent reference of the model itself
        assertNull("Parent reference must be null after reset", parent.getParent());

        // flags and payload must be cleared
        assertFalse("inError flag must be false after reset", parent.isInError());
        assertFalse("started flag must be false after reset", parent.isStarted());
        assertNull("Object payload must be null after reset", parent.getObject());
    }
}
