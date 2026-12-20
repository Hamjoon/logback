package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class Model_equals_21_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create two fresh Model instances
        Model m1 = new Model();
        Model m2 = new Model();

        // common field values
        String body = "some body text";
        int line = 42;
        String tag = "myTag";

        // a sub‑model list (contains a single empty Model)
        Model child = new Model();
        List<Model> subModels = new ArrayList<>();
        subModels.add(child);

        // set identical state on both objects via reflection
        setField(m1, "bodyText", body);
        setField(m1, "lineNumber", line);
        setField(m1, "tag", tag);
        setField(m1, "subModels", subModels);

        setField(m2, "bodyText", body);
        setField(m2, "lineNumber", line);
        setField(m2, "tag", tag);
        setField(m2, "subModels", subModels);

        // reflexive, symmetric and consistent equality
        assertTrue("Objects with identical state must be equal", m1.equals(m2));
        assertTrue("Symmetry: second object must also be equal to first", m2.equals(m1));
        assertTrue("Object must be equal to itself", m1.equals(m1));

        // inequality when a field differs (bodyText)
        setField(m2, "bodyText", "different body");
        assertFalse("Objects differing in bodyText must not be equal", m1.equals(m2));

        // restore bodyText and change lineNumber
        setField(m2, "bodyText", body);
        setField(m2, "lineNumber", 99);
        assertFalse("Objects differing in lineNumber must not be equal", m1.equals(m2));

        // restore lineNumber and change tag
        setField(m2, "lineNumber", line);
        setField(m2, "tag", "otherTag");
        assertFalse("Objects differing in tag must not be equal", m1.equals(m2));

        // restore tag and change subModels
        setField(m2, "tag", tag);
        setField(m2, "subModels", Collections.emptyList());
        assertFalse("Objects differing in subModels must not be equal", m1.equals(m2));

        // null comparison
        assertFalse("Object must not be equal to null", m1.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", m1.equals("a string"));
    }

    /**
     * Utility that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        // handle primitive int specially
        if (f.getType() == int.class && value instanceof Integer) {
            f.setInt(target, (Integer) value);
        } else {
            f.set(target, value);
        }
    }
}
