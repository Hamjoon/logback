package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link DefineModel#equals(Object)}.
 *
 * The original test failed because the fields {@code name} and {@code value}
 * are declared in a superclass of {@link DefineModel}.  Using
 * {@code Class#getDeclaredField} on {@link DefineModel} therefore threw a
 * {@code NoSuchFieldException}.  The fix introduces a small helper that walks
 * the class hierarchy to locate the fields, making the test robust against
 * implementation‑detail changes.
 */
public class DefineModel_equals_6_STest {

    /**
     * Retrieves a {@link Field} with the given name from the supplied class or any
     * of its super‑classes. The returned field is made accessible.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field getFieldRecursively(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testEquals() throws Exception {
        // create two instances with identical state
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        // obtain the (possibly inherited) private fields 'name' and 'value'
        Field nameField = getFieldRecursively(DefineModel.class, "name");
        Field valueField = getFieldRecursively(DefineModel.class, "value");

        // initialise both objects with the same data
        nameField.set(dm1, "myName");
        valueField.set(dm1, "myValue");
        nameField.set(dm2, "myName");
        valueField.set(dm2, "myValue");

        // objects with same content should be equal
        assertTrue("Objects with identical fields must be equal", dm1.equals(dm2));
        assertTrue("Equality must be symmetric", dm2.equals(dm1));

        // equality must be false when compared with null
        assertFalse("Object must not be equal to null", dm1.equals(null));

        // equality must be false when compared with an unrelated type
        assertFalse("Object must not be equal to an instance of another class", dm1.equals("some string"));

        // change one field and verify inequality
        nameField.set(dm2, "differentName");
        assertFalse("Objects with different 'name' should not be equal", dm1.equals(dm2));

        // restore name, change value and verify inequality
        nameField.set(dm2, "myName");
        valueField.set(dm2, "differentValue");
        assertFalse("Objects with different 'value' should not be equal", dm1.equals(dm2));
    }
}
