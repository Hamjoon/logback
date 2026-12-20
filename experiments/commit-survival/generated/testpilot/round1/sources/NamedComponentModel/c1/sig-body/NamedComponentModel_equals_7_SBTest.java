package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_equals_7_SBTest {

    @Test
    public void testEquals() {
        // Create first instance and set its name
        NamedComponentModel first = new NamedComponentModel();
        first.setName("myComponent");

        // Reflexivity: object must be equal to itself
        assertTrue("Object should be equal to itself", first.equals(first));

        // Null comparison: must return false
        assertFalse("Object should not be equal to null", first.equals(null));

        // Different class comparison: must return false
        assertFalse("Object should not be equal to an instance of another class",
                first.equals("some string"));

        // Different name: must return false
        NamedComponentModel differentName = new NamedComponentModel();
        differentName.setName("otherComponent");
        assertFalse("Objects with different names should not be equal",
                first.equals(differentName));

        // Same name: must return true
        NamedComponentModel sameName = new NamedComponentModel();
        sameName.setName("myComponent");
        assertTrue("Objects with the same name should be equal", first.equals(sameName));

        // Symmetry check
        assertTrue("Equality should be symmetric", sameName.equals(first));
    }
}
