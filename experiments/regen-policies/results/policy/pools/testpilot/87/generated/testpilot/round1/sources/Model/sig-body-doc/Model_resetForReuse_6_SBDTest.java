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
 * Tests for {@link Model#resetForReuse()}.
 */
public class Model_resetForReuse_6_SBDTest {

    /**
     * Verifies that {@code resetForReuse()} clears the {@code handled} and {@code skipped}
     * flags of the model and recursively invokes {@code resetForReuse()} on all sub‑models.
     */
    @Test
    public void testResetForReuse() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete Model instance (Model is abstract in the library)
        // --------------------------------------------------------------------
        Model parent = new Model() {
            // No additional behaviour needed for the test
        };

        // --------------------------------------------------------------------
        // 2. Force the internal state to a non‑default condition:
        //    handled = true, skipped = true
        // --------------------------------------------------------------------
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        handledField.setBoolean(parent, true);

        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        skippedField.setBoolean(parent, true);

        // --------------------------------------------------------------------
        // 3. Prepare a mock sub‑model and inject it into the parent's sub‑model list
        // --------------------------------------------------------------------
        Model subModelMock = Mockito.mock(Model.class);

        // The field that stores sub‑models is called "subModels" in the source comment.
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) subModelsField.get(parent);
        subModels.add(subModelMock);

        // --------------------------------------------------------------------
        // 4. Invoke the method under test
        // --------------------------------------------------------------------
        parent.resetForReuse();

        // --------------------------------------------------------------------
        // 5. Assert that the flags have been cleared
        // --------------------------------------------------------------------
        assertFalse("handled flag should be cleared", handledField.getBoolean(parent));
        assertFalse("skipped flag should be cleared", skippedField.getBoolean(parent));

        // --------------------------------------------------------------------
        // 6. Verify that the sub‑model's resetForReuse() was called exactly once
        // --------------------------------------------------------------------
        Mockito.verify(subModelMock, Mockito.times(1)).resetForReuse();
    }
}
