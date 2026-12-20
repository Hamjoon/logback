package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link Model#resetForReuse()} method.
 */
public class Model_resetForReuse_6_SBTest {

    @Test
    public void testResetForReuse() throws Exception {
        // Create a concrete instance of Model (Model is likely abstract, so we use an anonymous subclass)
        Model model = new Model() {};

        // Force the internal state to a non‑default value
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        handledField.setBoolean(model, true);

        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        skippedField.setBoolean(model, true);

        // Prepare a mock sub‑model and inject it into the private subModels collection
        Model subModel = Mockito.mock(Model.class);
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) subModelsField.get(model);
        if (subModels == null) {
            subModels = new ArrayList<>();
            subModelsField.set(model, subModels);
        }
        subModels.add(subModel);

        // Execute the method under test
        model.resetForReuse();

        // Verify that the flags have been cleared
        assertFalse("handled flag should be false after reset", handledField.getBoolean(model));
        assertFalse("skipped flag should be false after reset", skippedField.getBoolean(model));

        // Verify that the sub‑model's resetForReuse() was invoked exactly once
        Mockito.verify(subModel, Mockito.times(1)).resetForReuse();
    }
}
