package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Model_addSubModel_16_STest {

    @Test
    public void testAddSubModel() throws Exception {
        // Arrange: create a parent model and a child model
        Model parent = new Model();
        Model child = new Model();

        // Act: add the child as a sub‑model of the parent
        parent.addSubModel(child);

        // Assert: the parent should contain the child in its sub‑model collection
        List<Model> subModels = parent.getSubModels();
        assertThat("Parent's sub‑model list should contain the child", subModels, hasItem(child));

        // Assert: the child's parent reference should be set to the parent model.
        // The Model class does not expose a public getter for the parent, so we
        // use reflection to read the private field.
        Field parentField = Model.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(child);
        assertSame("Child's parent should be the parent model after addition", parent, actualParent);
    }
}
