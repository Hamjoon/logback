package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

public class Model_equals_21_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create two fresh Model instances
        Model m1 = new Model();
        Model m2 = new Model();

        // set identical field values via reflection
        setField(m1, "bodyText", "sample body");
        setField(m2, "bodyText", "sample body");

        setField(m1, "lineNumber", 42);
        setField(m2, "lineNumber", 42);

        setField(m1, "tag", "myTag");
        setField(m2, "tag", "myTag");

        List<Model> subList = new ArrayList<>();
        // add a dummy sub‑model to the list (could be the same instance for simplicity)
        Model subModel = new Model();
        setField(subModel, "bodyText", "sub");
        setField(subModel, "lineNumber", 1);
        setField(subModel, "tag", "subTag");
        setField(subModel, "subModels", new ArrayList<Model>());
        subList.add(subModel);

        setField(m1, "subModels", subList);
        setField(m2, "subModels", subList);

        // 1. reflexive
        assertTrue("Object should be equal to itself", m1.equals(m1));

        // 2. null comparison
        assertFalse("Object should not be equal to null", m1.equals(null));

        // 3. different class comparison
        assertFalse("Object should not be equal to an instance of another class", m1.equals("some string"));

        // 4. equal content
        assertTrue("Objects with identical field values should be equal", m1.equals(m2));

        // 5. change a field and verify inequality
        setField(m2, "lineNumber", 99);
        assertFalse("Objects differing in a field should not be equal", m1.equals(m2));
    }

    /**
     * Helper that sets a (possibly private) field on the given object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
