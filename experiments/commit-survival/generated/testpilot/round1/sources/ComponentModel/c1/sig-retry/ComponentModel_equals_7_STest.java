package ch.qos.logback.core.model;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ComponentModel_equals_7_STest {

    /**
     * Utility that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Field '" + fieldName + "' not found in " + target.getClass(), e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to set field '" + fieldName + "' in " + target.getClass(), e);
        }
    }

    @Test
    public void testEquals() {
        // two freshly created instances should be equal (all fields null/default)
        ComponentModel cm1 = new ComponentModel();
        ComponentModel cm2 = new ComponentModel();

        // reflexive
        assertTrue(cm1.equals(cm1));

        // symmetric with another default instance
        assertTrue(cm1.equals(cm2));
        assertTrue(cm2.equals(cm1));

        // comparison with null must be false
        assertFalse(cm1.equals(null));

        // comparison with an object of a different type must be false
        assertFalse(cm1.equals("some string"));

        // change the name of the first instance – they should no longer be equal
        setField(cm1, "name", "myComponent");
        assertFalse(cm1.equals(cm2));
        assertFalse(cm2.equals(cm1));

        // give the second instance the same name – equality should be restored
        setField(cm2, "name", "myComponent");
        assertTrue(cm1.equals(cm2));
        assertTrue(cm2.equals(cm1));

        // change the class (clazz) of the first instance – inequality again
        setField(cm1, "clazz", "com.example.MyClass");
        assertFalse(cm1.equals(cm2));
        assertFalse(cm2.equals(cm1));

        // set the same class on the second instance – equality restored
        setField(cm2, "clazz", "com.example.MyClass");
        assertTrue(cm1.equals(cm2));
        assertTrue(cm2.equals(cm1));
    }
}
