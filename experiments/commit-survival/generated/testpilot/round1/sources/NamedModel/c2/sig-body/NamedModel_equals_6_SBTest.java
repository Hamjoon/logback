package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // Create first instance and set its name
        NamedModel model1 = new NamedModel();
        model1.setName("testName");

        // Reflexive: object must be equal to itself
        assertTrue("Object should be equal to itself", model1.equals(model1));

        // Null comparison: must return false
        assertFalse("Object should not be equal to null", model1.equals(null));

        // Different class comparison: must return false
        assertFalse("Object should not be equal to an instance of another class",
                model1.equals("some string"));

        // Equality with another NamedModel having the same name
        NamedModel model2 = new NamedModel();
        model2.setName("testName");
        assertTrue("Objects with the same name should be equal", model1.equals(model2));
        // Symmetry check
        assertTrue("Equality should be symmetric", model2.equals(model1));

        // Inequality with a NamedModel having a different name
        NamedModel model3 = new NamedModel();
        model3.setName("differentName");
        assertFalse("Objects with different names should not be equal", model1.equals(model3));
        // Ensure the reverse comparison also yields false
        assertFalse("Reverse comparison should also be false", model3.equals(model1));
    }
}
