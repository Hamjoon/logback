package ch.qos.logback.core.model;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelUtil_resetForReuse_1_STest {

    @Test
    public void testResetForReuse() {
        // ------------------------------------------------------------
        // Prepare a Model instance with a non‑trivial internal state
        // ------------------------------------------------------------
        Model model = new Model();          // object under test
        Model parent = new Model();         // dummy parent
        Model child = new Model();          // dummy child

        // Initialise the state using the public API (no reflection needed)
        model.setParent(parent);
        model.getChildren().add(child);
        Context mockContext = Mockito.mock(Context.class);
        model.setContext(mockContext);

        // ------------------------------------------------------------
        // Invoke the method under test
        // ------------------------------------------------------------
        ModelUtil.resetForReuse(model);

        // ------------------------------------------------------------
        // Verify that the internal state has been cleared
        // ------------------------------------------------------------
        // parent must be cleared
        assertNull("Parent should be null after resetForReuse", model.getParent());

        // children list must be cleared (not null and empty)
        assertNotNull("Children collection should not be null after resetForReuse", model.getChildren());
        assertTrue("Children collection should be empty after resetForReuse",
                model.getChildren().isEmpty());

        // context must be cleared
        assertNull("Context should be null after resetForReuse", model.getContext());
    }
}
