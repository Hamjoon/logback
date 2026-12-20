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
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testHashCode() throws Exception {
        // Prepare first model instance
        Model m1 = new Model();
        setField(m1, "bodyText", "sample body");
        setField(m1, "lineNumber", 42);
        setField(m1, "tag", "myTag");
        List<Model> subModels1 = new ArrayList<>();
        setField(m1, "subModels", subModels1);

        // Prepare second model instance with identical state
        Model m2 = new Model();
        setField(m2, "bodyText", "sample body");
        setField(m2, "lineNumber", 42);
        setField(m2, "tag", "myTag");
        List<Model> subModels2 = new ArrayList<>();
        setField(m2, "subModels", subModels2);

        // Hash codes must be equal for equal state
        assertEquals("Hash codes should be equal for models with identical fields",
                m1.hashCode(), m2.hashCode());

        // Change a field in the second model and verify hash code changes
        setField(m2, "tag", "differentTag");
        assertNotEquals("Hash codes should differ after mutating a field",
                m1.hashCode(), m2.hashCode());

        // Revert the change and verify hash codes become equal again
        setField(m2, "tag", "myTag");
        assertEquals("Hash codes should be equal again after restoring original state",
                m1.hashCode(), m2.hashCode());
    }
}
