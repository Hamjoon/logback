package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SerializeModelModel#equals(Object)}.
 *
 * The test covers the contract of {@code equals}:
 * <ul>
 *   <li>reflexivity</li>
 *   <li>null comparison</li>
 *   <li>different type comparison</li>
 *   <li>equality when the {@code file} field is equal</li>
 *   <li>inequality when the {@code file} field differs</li>
 * </ul>
 */
public class SerializeModelModel_equals_4_SBTest {

    @Test
    public void testEquals() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create two fresh instances
        // --------------------------------------------------------------------
        SerializeModelModel modelA = new SerializeModelModel();
        SerializeModelModel modelB = new SerializeModelModel();

        // --------------------------------------------------------------------
        // 2. Access the private 'file' field via reflection
        // --------------------------------------------------------------------
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Reflexivity: an object must be equal to itself
        // --------------------------------------------------------------------
        assertTrue("Object should be equal to itself", modelA.equals(modelA));

        // --------------------------------------------------------------------
        // 4. Null comparison: must return false
        // --------------------------------------------------------------------
        assertFalse("Object should not be equal to null", modelA.equals(null));

        // --------------------------------------------------------------------
        // 5. Different class comparison: must return false
        // --------------------------------------------------------------------
        assertFalse("Object should not be equal to an instance of another class",
                modelA.equals(new Object()));

        // --------------------------------------------------------------------
        // 6. Equality when 'file' fields are equal
        // --------------------------------------------------------------------
        String sameFile = "config.xml";
        fileField.set(modelA, sameFile);
        fileField.set(modelB, sameFile);

        assertTrue("Objects with identical 'file' values should be equal",
                modelA.equals(modelB));
        // also test symmetry
        assertTrue("Symmetric equality should hold", modelB.equals(modelA));

        // --------------------------------------------------------------------
        // 7. Inequality when 'file' fields differ
        // --------------------------------------------------------------------
        fileField.set(modelB, "different.xml");
        assertFalse("Objects with different 'file' values should not be equal",
                modelA.equals(modelB));
        // symmetry again
        assertFalse("Symmetric inequality should hold", modelB.equals(modelA));
    }
}
