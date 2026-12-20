package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@link Model#resetForReuse()} method.
 */
public class Model_resetForReuse_6_SBTest {

    @Test
    public void testResetForReuse() throws Exception {
        // Create a concrete instance of Model (anonymous subclass)
        Model mainModel = new Model() {
            // no additional behaviour needed
        };

        // Use reflection to set the internal state to non‑default values
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        handledField.setBoolean(mainModel, true);

        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        skippedField.setBoolean(mainModel, true);

        // Create a mock sub‑model and inject it into the main model's subModels list
        Model subModel = Mockito.mock(Model.class);
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) subModelsField.get(mainModel);
        subModels.add(subModel);

        // Exercise the method under test
        mainModel.resetForReuse();

        // Verify that the main model's flags have been cleared
        assertFalse("handled flag should be false after reset", handledField.getBoolean(mainModel));
        assertFalse("skipped flag should be false after reset", skippedField.getBoolean(mainModel));

        // Verify that the sub‑model's resetForReuse() was invoked exactly once
        Mockito.verify(subModel, Mockito.times(1)).resetForReuse();
    }
}
