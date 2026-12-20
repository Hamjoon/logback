package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_equals_6_STest {

    @Test
    public void testEquals() {
        // Create two instances with identical state
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        dm1.setName("myDefine");
        dm2.setName("myDefine");

        dm1.setClassName("com.example.MyClass");
        dm2.setClassName("com.example.MyClass");

        dm1.setScope("context");
        dm2.setScope("context");

        // Reflexive
        assertTrue(dm1.equals(dm1));

        // Symmetric and logical equality
        assertTrue(dm1.equals(dm2));
        assertTrue(dm2.equals(dm1));

        // Inequality when a field differs (different name)
        DefineModel dm3 = new DefineModel();
        dm3.setName("otherDefine");
        dm3.setClassName("com.example.MyClass");
        dm3.setScope("context");
        assertFalse(dm1.equals(dm3));

        // Inequality with null
        assertFalse(dm1.equals(null));

        // Inequality with an object of a different type
        assertFalse(dm1.equals("some string"));
    }
}
