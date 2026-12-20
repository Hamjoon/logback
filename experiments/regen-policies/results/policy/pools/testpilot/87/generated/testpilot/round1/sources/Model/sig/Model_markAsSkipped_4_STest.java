package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link Model#markAsSkipped()}.
 * The test verifies that invoking {@code markAsSkipped()} changes at least one
 * boolean field inside the {@link Model} instance from {@code false} to {@code true}.
 * This approach works even if the concrete API of {@code Model} does not expose
 * a public accessor for the skipped state.
 */
public class Model_markAsSkipped_4_STest {

    @Test
    public void testMarkAsSkipped() throws Exception {
        // Arrange: create a fresh Model instance and record the initial boolean field values.
        Model model = new Model();
        Map<String, Boolean> beforeValues = new HashMap<>();

        for (Field field : Model.class.getDeclaredFields()) {
            if (field.getType() == boolean.class) {
                field.setAccessible(true);
                beforeValues.put(field.getName(), field.getBoolean(model));
            }
        }

        // Act: invoke the method under test.
        model.markAsSkipped();

        // Assert: at least one boolean field should have transitioned from false to true.
        boolean changed = false;
        for (Field field : Model.class.getDeclaredFields()) {
            if (field.getType() == boolean.class) {
                field.setAccessible(true);
                boolean after = field.getBoolean(model);
                Boolean before = beforeValues.get(field.getName());
                if (before != null && !before && after) {
                    changed = true;
                    break;
                }
            }
        }

        assertTrue("markAsSkipped() should set a boolean flag to true", changed);
    }
}
