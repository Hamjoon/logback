package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Model_getSubModels_15_SBTest {

    @Test
    public void testGetSubModels() {
        // Arrange: create a Model instance
        Model model = new Model();

        // Act & Assert: the sub‑model list should be non‑null and initially empty
        assertNotNull("subModels list should not be null", model.getSubModels());
        assertTrue("subModels list should be empty initially", model.getSubModels().isEmpty());

        // Keep a reference to the list returned by getSubModels()
        java.util.List<Model> firstListReference = model.getSubModels();

        // Add a new sub‑model via the returned list
        Model subModel = new Model();
        firstListReference.add(subModel);

        // The same list instance should now contain the added element
        assertSame("subModels list reference should stay the same", firstListReference, model.getSubModels());
        assertThat("subModels list should contain exactly one element", model.getSubModels(), hasSize(1));
        assertSame("the element in the list should be the subModel we added", subModel, model.getSubModels().get(0));
    }
}
