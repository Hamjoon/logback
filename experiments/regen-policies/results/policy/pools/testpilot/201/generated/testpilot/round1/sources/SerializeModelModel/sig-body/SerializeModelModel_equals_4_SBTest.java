package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SerializeModelModel#equals(Object)}.
 */
public class SerializeModelModel_equals_4_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create two fresh instances
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();

        // obtain the private 'file' field (it is the only field used in equals)
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);

        // both have the same non‑null file value → should be equal
        fileField.set(m1, "config.xml");
        fileField.set(m2, "config.xml");
        assertTrue("Objects with identical file values must be equal", m1.equals(m2));
        assertTrue("Symmetry: second object must also consider first equal", m2.equals(m1));

        // same instance → must be equal
        assertTrue("Object must be equal to itself", m1.equals(m1));

        // null comparison → must be false
        assertFalse("Object must not be equal to null", m1.equals(null));

        // different class → must be false
        assertFalse("Object must not be equal to an instance of another class", m1.equals("some string"));

        // change file in the second instance → must not be equal
        fileField.set(m2, "other-config.xml");
        assertFalse("Objects with different file values must not be equal", m1.equals(m2));

        // both files null → should be equal (Objects.equals handles nulls)
        fileField.set(m1, null);
        fileField.set(m2, null);
        assertTrue("Objects with both file fields null must be equal", m1.equals(m2));
    }
}
