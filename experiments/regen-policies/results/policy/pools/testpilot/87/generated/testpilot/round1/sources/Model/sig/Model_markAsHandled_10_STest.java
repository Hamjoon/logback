package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link Model#markAsHandled()}.
 *
 * The test creates a concrete instance of {@link Model} (or an anonymous subclass
 * if {@code Model} is abstract), records the values of all {@code boolean} fields,
 * invokes {@code markAsHandled()}, and then verifies that at least one of those
 * fields has changed from {@code false} to {@code true}. This matches the
 * expected contract of {@code markAsHandled()} – it should mark the model as
 * handled by setting an internal flag.
 */
public class Model_markAsHandled_10_STest {

    @Test
    public void testMarkAsHandled() throws Exception {
        // Create a concrete instance of Model. If Model is abstract this creates an
        // anonymous subclass; if it is concrete the same works.
        Model model = new Model() {};

        // Collect all boolean fields declared in Model (including private ones).
        Map<Field, Boolean> beforeValues = new HashMap<>();
        for (Field field : Model.class.getDeclaredFields()) {
            if (field.getType() == boolean.class) {
                field.setAccessible(true);
                beforeValues.put(field, field.getBoolean(model));
            }
        }

        // Sanity check: the class should have at least one boolean field that can be
        // used to indicate the "handled" state.
        assertFalse("Model should declare at least one boolean field", beforeValues.isEmpty());

        // Invoke the method under test.
        model.markAsHandled();

        // Verify that at least one boolean field changed from false to true.
        boolean changed = false;
        for (Map.Entry<Field, Boolean> entry : beforeValues.entrySet()) {
            boolean after = entry.getKey().getBoolean(model);
            if (!entry.getValue() && after) {
                changed = true;
                break;
            }
        }

        assertTrue("markAsHandled() should set a boolean flag from false to true", changed);
    }
}
