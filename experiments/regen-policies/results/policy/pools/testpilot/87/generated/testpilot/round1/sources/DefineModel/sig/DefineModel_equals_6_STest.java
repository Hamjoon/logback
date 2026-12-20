package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_equals_6_STest {

    @Test
    public void testEquals() {
        // equal objects – same property values
        DefineModel dm1 = new DefineModel();
        dm1.setName("myName");
        dm1.setValue("myValue");
        dm1.setScope("myScope");

        DefineModel dm2 = new DefineModel();
        dm2.setName("myName");
        dm2.setValue("myValue");
        dm2.setScope("myScope");

        // reflexive
        assertTrue(dm1.equals(dm1));
        // symmetric
        assertTrue(dm1.equals(dm2));
        assertTrue(dm2.equals(dm1));
        // transitive (dm1 == dm2 and dm2 == dm3 => dm1 == dm3)
        DefineModel dm3 = new DefineModel();
        dm3.setName("myName");
        dm3.setValue("myValue");
        dm3.setScope("myScope");
        assertTrue(dm2.equals(dm3));
        assertTrue(dm1.equals(dm3));

        // different value – should not be equal
        DefineModel dmDiffValue = new DefineModel();
        dmDiffValue.setName("myName");
        dmDiffValue.setValue("otherValue");
        dmDiffValue.setScope("myScope");
        assertFalse(dm1.equals(dmDiffValue));

        // different name – should not be equal
        DefineModel dmDiffName = new DefineModel();
        dmDiffName.setName("otherName");
        dmDiffName.setValue("myValue");
        dmDiffName.setScope("myScope");
        assertFalse(dm1.equals(dmDiffName));

        // different scope – should not be equal
        DefineModel dmDiffScope = new DefineModel();
        dmDiffScope.setName("myName");
        dmDiffScope.setValue("myValue");
        dmDiffScope.setScope("otherScope");
        assertFalse(dm1.equals(dmDiffScope));

        // comparison with null – should be false
        assertFalse(dm1.equals(null));

        // comparison with an unrelated type – should be false
        assertFalse(dm1.equals("some string"));
    }
}
