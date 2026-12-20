package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_equals_7_STest {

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
        cm1.setName("myComponent");
        assertFalse(cm1.equals(cm2));
        assertFalse(cm2.equals(cm1));

        // give the second instance the same name – equality should be restored
        cm2.setName("myComponent");
        assertTrue(cm1.equals(cm2));
        assertTrue(cm2.equals(cm1));

        // change the class (clazz) of the first instance – inequality again
        cm1.setClazz("com.example.MyClass");
        assertFalse(cm1.equals(cm2));
        assertFalse(cm2.equals(cm1));

        // set the same class on the second instance – equality restored
        cm2.setClazz("com.example.MyClass");
        assertTrue(cm1.equals(cm2));
        assertTrue(cm2.equals(cm1));
    }
}
