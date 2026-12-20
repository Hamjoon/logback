package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create two ComponentModel instances with identical state
        ComponentModel cm1 = new ComponentModel();
        cm1.setName("myComponent");
        cm1.setClassName("com.example.MyClass");

        ComponentModel cm2 = new ComponentModel();
        cm2.setName("myComponent");
        cm2.setClassName("com.example.MyClass");

        // Objects that are equal must have the same hash code
        assertEquals("Hash codes should be equal for equal objects", cm1.hashCode(), cm2.hashCode());

        // Change a significant field in the second instance
        cm2.setName("differentComponent");

        // After the state change, the hash codes should differ (high probability)
        assertNotEquals("Hash codes should differ after state change", cm1.hashCode(), cm2.hashCode());
    }
}
