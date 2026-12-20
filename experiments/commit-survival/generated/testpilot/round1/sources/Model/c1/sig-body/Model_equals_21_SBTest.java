package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Tests for {@link Model#equals(Object)}.
 * All assertions are performed inside a single @Test method as required.
 */
public class Model_equals_21_SBTest {

    @Test
    public void testEquals() throws Exception {
        // ---- Helper to set private fields via reflection ----
        java.util.function.BiConsumer<Model, Object> setField = (model, value) -> {
            try {
                // Determine which field we are setting based on the value's type
                // (this is just a convenience for the test – we know the order we will call it)
                Field field;
                if (value instanceof String) {
                    // first String is bodyText, second is tag
                    if (Objects.isNull(getFieldValue(model, "bodyText"))) {
                        field = Model.class.getDeclaredField("bodyText");
                    } else {
                        field = Model.class.getDeclaredField("tag");
                    }
                } else if (value instanceof Integer) {
                    field = Model.class.getDeclaredField("lineNumber");
                } else if (value instanceof List) {
                    field = Model.class.getDeclaredField("subModels");
                } else {
                    throw new IllegalArgumentException("Unsupported field type");
                }
                field.setAccessible(true);
                field.set(model, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // ---- Create first model instance with a specific state ----
        Model m1 = new Model(); // assumes a no‑arg constructor exists
        setField.accept(m1, "body");                     // bodyText
        setField.accept(m1, 42);                         // lineNumber
        List<Model> subList = new ArrayList<>();
        Model child = new Model();
        setField.accept(child, "childBody");
        setField.accept(child, 1);
        setField.accept(child, new ArrayList<Model>());
        setField.accept(child, "childTag");
        subList.add(child);
        setField.accept(m1, subList);                    // subModels
        setField.accept(m1, "tag");                      // tag

        // ---- Equality with itself (reflexive) ----
        assertTrue("Model should be equal to itself", m1.equals(m1));

        // ---- Equality with null (should be false) ----
        assertFalse("Model should not be equal to null", m1.equals(null));

        // ---- Equality with different class (should be false) ----
        assertFalse("Model should not be equal to an object of another class", m1.equals("some string"));

        // ---- Equality with another instance having identical state ----
        Model m2 = new Model();
        setField.accept(m2, "body");                     // bodyText
        setField.accept(m2, 42);                         // lineNumber
        // clone subModels list (deep copy of child)
        Model child2 = new Model();
        setField.accept(child2, "childBody");
        setField.accept(child2, 1);
        setField.accept(child2, new ArrayList<Model>());
        setField.accept(child2, "childTag");
        List<Model> subList2 = new ArrayList<>();
        subList2.add(child2);
        setField.accept(m2, subList2);                   // subModels
        setField.accept(m2, "tag");                      // tag

        assertTrue("Models with identical field values should be equal", m1.equals(m2));
        assertTrue("Equality should be symmetric", m2.equals(m1));

        // ---- Equality with a different model (different bodyText) ----
        Model m3 = new Model();
        setField.accept(m3, "differentBody");           // bodyText
        setField.accept(m3, 42);
        setField.accept(m3, subList);
        setField.accept(m3, "tag");
        assertFalse("Models differing in bodyText should not be equal", m1.equals(m3));

        // ---- Equality with a different model (different lineNumber) ----
        Model m4 = new Model();
        setField.accept(m4, "body");
        setField.accept(m4, 99);                         // different lineNumber
        setField.accept(m4, subList);
        setField.accept(m4, "tag");
        assertFalse("Models differing in lineNumber should not be equal", m1.equals(m4));

        // ---- Equality with a different model (different subModels) ----
        Model m5 = new Model();
        setField.accept(m5, "body");
        setField.accept(m5, 42);
        setField.accept(m5, new ArrayList<Model>());     // empty subModels
        setField.accept(m5, "tag");
        assertFalse("Models differing in subModels should not be equal", m1.equals(m5));

        // ---- Equality with a different model (different tag) ----
        Model m6 = new Model();
        setField.accept(m6, "body");
        setField.accept(m6, 42);
        setField.accept(m6, subList);
        setField.accept(m6, "differentTag");
        assertFalse("Models differing in tag should not be equal", m1.equals(m6));
    }

    // Utility to read a private field value (used only by the helper above)
    private static Object getFieldValue(Model model, String fieldName) throws Exception {
        Field f = Model.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(model);
    }
}
