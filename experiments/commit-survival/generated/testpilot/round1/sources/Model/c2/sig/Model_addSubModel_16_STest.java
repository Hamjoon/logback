package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Unit test for {@link Model#addSubModel(Model)}.
 * Verifies that a sub‑model added to a parent model is correctly stored
 * and retrievable via {@code getSubModels()}.
 */
public class Model_addSubModel_16_STest {

    @Test
    public void testAddSubModel() {
        // Arrange: create a parent model and a child model
        Model parent = new Model();
        Model child  = new Model();

        // Act: add the child as a sub‑model of the parent
        parent.addSubModel(child);

        // Assert: the parent should now contain exactly one sub‑model,
        // which is the child we added.
        List<Model> subModels = parent.getSubModels();   // assumed accessor
        assertNotNull("Sub‑model list must not be null after addSubModel", subModels);
        assertThat("Parent should contain exactly one sub‑model", subModels, Matchers.hasSize(1));
        assertThat("The stored sub‑model must be the one that was added", subModels, Matchers.contains(child));
    }
}
