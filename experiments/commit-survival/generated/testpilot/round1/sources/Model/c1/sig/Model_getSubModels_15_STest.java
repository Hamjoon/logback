package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Model#getSubModels()}.
 */
public class Model_getSubModels_15_STest {

    @Test
    public void testGetSubModels() {
        // Create a parent model and two child models
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();

        // Initially the sub‑model list should be empty
        assertTrue("Sub‑model list should be empty initially", parent.getSubModels().isEmpty());

        // Add the child models to the parent
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // Retrieve the sub‑models and verify the contents and order
        assertThat("Sub‑model list should contain the added models in order",
                parent.getSubModels(),
                Matchers.contains(child1, child2));

        // Verify that the returned list is the same instance used internally
        // (modifying it should affect the parent model)
        parent.getSubModels().clear();
        assertTrue("Clearing the returned list should affect the parent", parent.getSubModels().isEmpty());
    }
}
