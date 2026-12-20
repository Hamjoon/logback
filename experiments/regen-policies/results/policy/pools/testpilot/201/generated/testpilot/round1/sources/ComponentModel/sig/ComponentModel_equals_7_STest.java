package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_equals_7_STest {

    @Test
    public void testEquals() {
        // Reflexivity
        ComponentModel cm = new ComponentModel();
        assertTrue("Object must be equal to itself", cm.equals(cm));

        // Null comparison
        assertFalse("Object must not be equal to null", cm.equals(null));

        // Different class comparison
        assertFalse("Object must not be equal to an instance of another class", cm.equals("some string"));

        // Two distinct instances with identical state should be equal
        ComponentModel cm1 = new ComponentModel();
        cm1.setName("myComponent");
        cm1.setClassName("com.example.MyComponent");

        ComponentModel cm2 = new ComponentModel();
        cm2.setName("myComponent");
        cm2.setClassName("com.example.MyComponent");

        assertTrue("Instances with identical state must be equal (symmetry)", cm1.equals(cm2));
        assertTrue("Symmetric equality must hold", cm2.equals(cm1));

        // Changing a significant field must break equality
        ComponentModel cm3 = new ComponentModel();
        cm3.setName("myComponent");
        cm3.setClassName("com.example.OtherComponent");

        assertFalse("Instances differing in className must not be equal", cm1.equals(cm3));
        assertFalse("Symmetric inequality must hold", cm3.equals(cm1));
    }
}
