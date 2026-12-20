package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Tests the {@link Model#resetForReuse()} method.
 *
 * The test creates a concrete instance of {@code Model} (using an anonymous
 * subclass if the class is abstract), populates any {@code List} and {@code Map}
 * fields with dummy data, invokes {@code resetForReuse()}, and then verifies
 * that those collections have been cleared.  It also checks that a boolean
 * field named {@code started} (if present) is reset to {@code false}.
 */
public class Model_resetForReuse_6_STest {

    @Test
    public void testResetForReuse() throws Exception {
        // Create a concrete Model instance (anonymous subclass works for both
        // abstract and concrete Model classes).
        Model model = new Model() {
            // No additional behaviour required.
        };

        // Populate every List and Map field with dummy data.
        for (Field f : Model.class.getDeclaredFields()) {
            f.setAccessible(true);
            Class<?> type = f.getType();

            if (List.class.isAssignableFrom(type)) {
                //noinspection unchecked
                List<Object> list = (List<Object>) f.get(model);
                if (list == null) {
                    list = new java.util.ArrayList<>();
                    f.set(model, list);
                }
                list.add("dummy");
            } else if (Map.class.isAssignableFrom(type)) {
                //noinspection unchecked
                Map<Object, Object> map = (Map<Object, Object>) f.get(model);
                if (map == null) {
                    map = new java.util.HashMap<>();
                    f.set(model, map);
                }
                map.put("key", "value");
            }
        }

        // Determine whether the class actually declares any List or Map fields.
        boolean hasListField = false;
        boolean hasMapField = false;
        for (Field f : Model.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                hasListField = true;
            } else if (Map.class.isAssignableFrom(f.getType())) {
                hasMapField = true;
            }
        }

        // Pre‑condition checks: ensure that at least one List and/or Map was
        // populated so that the test is meaningful.
        if (hasListField) {
            boolean hasList = false;
            for (Field f : Model.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    //noinspection unchecked
                    List<?> list = (List<?>) f.get(model);
                    if (list != null && !list.isEmpty()) {
                        hasList = true;
                        break;
                    }
                }
            }
            assertTrue("Model should have at least one List field populated for the test", hasList);
        }

        if (hasMapField) {
            boolean hasMap = false;
            for (Field f : Model.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    //noinspection unchecked
                    Map<?, ?> map = (Map<?, ?>) f.get(model);
                    if (map != null && !map.isEmpty()) {
                        hasMap = true;
                        break;
                    }
                }
            }
            assertTrue("Model should have at least one Map field populated for the test", hasMap);
        }

        // Invoke the method under test.
        model.resetForReuse();

        // Verify that all List and Map fields have been cleared.
        for (Field f : Model.class.getDeclaredFields()) {
            f.setAccessible(true);
            Class<?> type = f.getType();

            if (List.class.isAssignableFrom(type)) {
                //noinspection unchecked
                List<?> list = (List<?>) f.get(model);
                // The contract of resetForReuse is to clear the collection,
                // not to set it to null.
                assertNotNull("List field '" + f.getName() + "' should not be null after reset", list);
                assertTrue("List field '" + f.getName() + "' should be empty after reset", list.isEmpty());
            } else if (Map.class.isAssignableFrom(type)) {
                //noinspection unchecked
                Map<?, ?> map = (Map<?, ?>) f.get(model);
                assertNotNull("Map field '" + f.getName() + "' should not be null after reset", map);
                assertTrue("Map field '" + f.getName() + "' should be empty after reset", map.isEmpty());
            } else if (type == boolean.class && f.getName().equalsIgnoreCase("started")) {
                boolean started = f.getBoolean(model);
                assertFalse("Boolean field 'started' should be false after reset", started);
            }
        }
    }
}
