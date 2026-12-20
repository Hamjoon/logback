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
            // If the field is declared in a superclass (e.g., Model extends another class)
            // we walk up the hierarchy.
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
            throw new RuntimeException("Field '" + fieldName + "' not found in class hierarchy.", e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testHashCode() {
        // -------------------------------------------------
        // Build first model (m1) with a full state
        // -------------------------------------------------
        Model m1 = new Model();

        setField(m1, "bodyText", "some body");
        setField(m1, "lineNumber", 42);
        setField(m1, "tag", "myTag");

        List<Model> subModels1 = new ArrayList<>();
        Model child1 = new Model();
        setField(child1, "bodyText", "child body");
        setField(child1, "lineNumber", 1);
        setField(child1, "tag", "childTag");
        subModels1.add(child1);

        setField(m1, "subModels", subModels1);

        // -------------------------------------------------
        // Build second model (m2) with identical state
        // -------------------------------------------------
        Model m2 = new Model();

        setField(m2, "bodyText", "some body");
        setField(m2, "lineNumber", 42);
        setField(m2, "tag", "myTag");

        List<Model> subModels2 = new ArrayList<>();
        Model child2 = new Model();
        setField(child2, "bodyText", "child body");
        setField(child2, "lineNumber", 1);
        setField(child2, "tag", "childTag");
        subModels2.add(child2);

        setField(m2, "subModels", subModels2);

        // -------------------------------------------------
        // Verify that equal logical state yields equal hash codes
        // -------------------------------------------------
        assertEquals(
                "Hash codes should be equal for identical state",
                m1.hashCode(),
                m2.hashCode()
        );

        // -------------------------------------------------
        // Mutate a field that participates in hashCode computation
        // -------------------------------------------------
        setField(m2, "tag", "differentTag");

        // -------------------------------------------------
        // The hash codes should now differ (high probability)
        // -------------------------------------------------
        assertNotEquals(
                "Hash codes should differ after state change",
                m1.hashCode(),
                m2.hashCode()
        );
    }
}
