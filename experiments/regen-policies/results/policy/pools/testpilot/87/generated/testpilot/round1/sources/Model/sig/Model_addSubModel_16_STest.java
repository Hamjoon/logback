package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Model_addSubModel_16_STest {

    @Test
    public void testAddSubModel() {
        // Arrange: create a parent model and a child model
        Model parent = new Model();
        Model child = new Model();

        // Act: add the child as a sub‑model of the parent
        parent.addSubModel(child);

        // Assert: the parent should contain the child in its sub‑model collection
        assertThat("Parent's sub‑model list should contain the child",
                parent.getSubModels(), hasItem(child));

        // Assert: the child's parent reference should be set to the parent model
        assertSame("Child's parent should be the parent model after addition", parent, child.getParent());
    }
}
