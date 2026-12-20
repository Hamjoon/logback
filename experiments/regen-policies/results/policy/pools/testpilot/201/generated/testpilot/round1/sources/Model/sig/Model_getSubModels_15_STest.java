package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Model#getSubModels()}.
 */
public class Model_getSubModels_15_STest {

    @Test
    public void testGetSubModels() throws Exception {
        // Create a concrete instance of the (possibly abstract) Model class.
        Model model = new Model() {
            // no additional behaviour needed for this test
        };

        // Verify the default state – an empty list (or null handled as empty).
        List<Model> defaultList = model.getSubModels();
        assertNotNull("Default sub‑model list should not be null", defaultList);
        assertTrue("Default sub‑model list should be empty", defaultList.isEmpty());

        // Prepare a list with a mocked sub‑model.
        Model subModel = Mockito.mock(Model.class);
        List<Model> injectedList = new ArrayList<>();
        injectedList.add(subModel);

        // Use reflection to inject the list into the private field of Model.
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        subModelsField.set(model, injectedList);

        // Retrieve the list via the public getter.
        List<Model> result = model.getSubModels();

        // The returned list should be the same instance we injected.
        assertThat("Returned list should be the injected instance",
                result, Matchers.sameInstance(injectedList));

        // It should contain exactly the mocked sub‑model.
        assertEquals("Returned list should contain one element", 1, result.size());
        assertSame("The element should be the mocked sub‑model", subModel, result.get(0));
    }
}
