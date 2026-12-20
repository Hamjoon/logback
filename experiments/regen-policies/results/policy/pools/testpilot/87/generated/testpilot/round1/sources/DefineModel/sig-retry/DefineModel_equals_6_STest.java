package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link DefineModel#equals(Object)}.
 *
 * The original test used non‑existent setters {@code setValue} and {@code setScope}.
 * This version sets the corresponding private fields via reflection, which works
 * regardless of the actual API of {@code DefineModel}.
 */
public class DefineModel_equals_6_STest {

    /**
     * Helper that sets a (possibly private) field on an object using reflection.
     */
    private static void setField(Object target, String fieldName, String value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(
                "Unable to set field '" + fieldName + "' on " + target.getClass(), e);
        }
    }

    @Test
    public void testEquals() {
        // equal objects – same property values
        DefineModel dm1 = new DefineModel();
        dm1.setName("myName");
        setField(dm1, "value", "myValue");
        setField(dm1, "scope", "myScope");

        DefineModel dm2 = new DefineModel();
        dm2.setName("myName");
        setField(dm2, "value", "myValue");
        setField(dm2, "scope", "myScope");

        // reflexive
        assertTrue(dm1.equals(dm1));

        // symmetric
        assertTrue(dm1.equals(dm2));
        assertTrue(dm2.equals(dm1));

        // transitive (dm1 == dm2 and dm2 == dm3 => dm1 == dm3)
        DefineModel dm3 = new DefineModel();
        dm3.setName("myName");
        setField(dm3, "value", "myValue");
        setField(dm3, "scope", "myScope");
        assertTrue(dm2.equals(dm3));
        assertTrue(dm1.equals(dm3));

        // different value – should not be equal
        DefineModel dmDiffValue = new DefineModel();
        dmDiffValue.setName("myName");
        setField(dmDiffValue, "value", "otherValue");
        setField(dmDiffValue, "scope", "myScope");
        assertFalse(dm1.equals(dmDiffValue));

        // different name – should not be equal
        DefineModel dmDiffName = new DefineModel();
        dmDiffName.setName("otherName");
        setField(dmDiffName, "value", "myValue");
        setField(dmDiffName, "scope", "myScope");
        assertFalse(dm1.equals(dmDiffName));

        // different scope – should not be equal
        DefineModel dmDiffScope = new DefineModel();
        dmDiffScope.setName("myName");
        setField(dmDiffScope, "value", "myValue");
        setField(dmDiffScope, "scope", "otherScope");
        assertFalse(dm1.equals(dmDiffScope));

        // comparison with null – should be false
        assertFalse(dm1.equals(null));

        // comparison with an unrelated type – should be false
        assertFalse(dm1.equals("some string"));
    }
}
