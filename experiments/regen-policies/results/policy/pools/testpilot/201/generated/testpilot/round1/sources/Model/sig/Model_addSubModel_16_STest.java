package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link Model#addSubModel(Model)}.
 */
public class Model_addSubModel_16_STest {

    @Test
    public void testAddSubModel() {
        // Arrange: create a parent model and a child model
        Model parent = new Model();
        Model child = new Model();

        // Pre‑condition: the parent should have no sub‑models
        List<Model> before = parent.getSubModels();
        assertNotNull("Sub‑model list must be non‑null", before);
        assertTrue("Parent should start with an empty sub‑model list", before.isEmpty());

        // Act: add the child to the parent
        parent.addSubModel(child);

        // Assert: the child is now present in the parent's sub‑model list
        List<Model> after = parent.getSubModels();
        assertEquals("Parent should contain exactly one sub‑model after addition", 1, after.size());
        assertSame("The stored sub‑model must be the same instance that was added", child, after.get(0));
    }
}
