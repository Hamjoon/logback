package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

public class Model_equals_21_SBTest {

    @Test
    public void testEquals() throws Exception {
        // Create two fresh Model instances
        Model m1 = new Model();
        Model m2 = new Model();

        // Prepare test data
        String bodyText = "sample body";
        int lineNumber = 42;
        List<Model> subModels = new ArrayList<>();
        subModels.add(new Model()); // dummy sub‑model
        String tag = "myTag";

        // Helper to set private fields via reflection
        setField(m1, "bodyText", bodyText);
        setField(m1, "lineNumber", lineNumber);
        setField(m1, "subModels", subModels);
        setField(m1, "tag", tag);

        setField(m2, "bodyText", bodyText);
        setField(m2, "lineNumber", lineNumber);
        setField(m2, "subModels", subModels);
        setField(m2, "tag", tag);

        // Reflexive, symmetric and transitive basics
        assertTrue("Objects with identical state must be equal", m1.equals(m2));
        assertTrue("Equality must be symmetric", m2.equals(m1));
        assertTrue("Object must be equal to itself", m1.equals(m1));

        // Change a single field and verify inequality
        setField(m2, "lineNumber", lineNumber + 1);
        assertFalse("Objects differing in lineNumber must not be equal", m1.equals(m2));

        // Restore lineNumber and change another field
        setField(m2, "lineNumber", lineNumber);
        setField(m2, "tag", "differentTag");
        assertFalse("Objects differing in tag must not be equal", m1.equals(m2));

        // Verify that equals returns false for null and unrelated types
        assertFalse("Model must not be equal to null", m1.equals(null));
        assertFalse("Model must not be equal to an object of another class", m1.equals("some string"));
    }

    // Utility method to set a private field via reflection
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
