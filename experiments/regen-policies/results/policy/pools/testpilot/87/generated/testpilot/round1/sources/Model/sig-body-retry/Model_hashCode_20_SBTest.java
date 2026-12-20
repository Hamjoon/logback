package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Model#hashCode()}.
 */
public class Model_hashCode_20_SBTest {

    /**
     * Utility that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // If the field is declared in a superclass, walk up the hierarchy.
            Class<?> cls = target.getClass().getSuperclass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            throw new RuntimeException("Field '" + fieldName + "' not found in " + target.getClass(), e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "'", e);
        }
    }

    @Test
    public void testHashCode() {
        // Prepare identical data for two Model instances
        String bodyText = "sample body";
        int lineNumber = 42;
        String tag = "myTag";

        // Create child models
        Model child1 = new Model();
        setField(child1, "bodyText", "child1");
        setField(child1, "lineNumber", 1);
        setField(child1, "tag", "c1");

        Model child2 = new Model();
        setField(child2, "bodyText", "child2");
        setField(child2, "lineNumber", 2);
        setField(child2, "tag", "c2");

        List<Model> subModels = new ArrayList<>();
        subModels.add(child1);
        subModels.add(child2);

        // First Model instance
        Model modelA = new Model();
        setField(modelA, "bodyText", bodyText);
        setField(modelA, "lineNumber", lineNumber);
        setField(modelA, "tag", tag);
        setField(modelA, "subModels", subModels);

        // Second Model instance with the same state
        Model modelB = new Model();
        setField(modelB, "bodyText", bodyText);
        setField(modelB, "lineNumber", lineNumber);
        setField(modelB, "tag", tag);
        // Use a new list instance but with equal content to ensure deep equality
        List<Model> subModelsCopy = new ArrayList<>(subModels);
        setField(modelB, "subModels", subModelsCopy);

        // Verify that equal objects have the same hash code
        assertEquals("Hash codes should be equal for models with identical state",
                modelA.hashCode(), modelB.hashCode());

        // Mutate one field in modelB and verify that the hash code changes
        setField(modelB, "tag", "differentTag");
        assertNotEquals("Hash codes should differ after mutating a field",
                modelA.hashCode(), modelB.hashCode());
    }
}
