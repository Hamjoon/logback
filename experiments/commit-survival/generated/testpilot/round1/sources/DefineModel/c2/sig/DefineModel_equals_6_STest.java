package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DefineModel_equals_6_STest {

    @Test
    public void testEquals() {
        // equal objects – same name and value
        DefineModel dm1 = new DefineModel();
        dm1.setName("myName");
        dm1.setValue("myValue");

        DefineModel dm2 = new DefineModel();
        dm2.setName("myName");
        dm2.setValue("myValue");

        // reflexive
        assertTrue(dm1.equals(dm1));

        // symmetric
        assertTrue(dm1.equals(dm2));
        assertTrue(dm2.equals(dm1));

        // consistency with hashCode (optional, but good practice)
        assertEquals(dm1.hashCode(), dm2.hashCode());

        // comparison with null – must be false
        assertFalse(dm1.equals(null));

        // comparison with different type – must be false
        assertFalse(dm1.equals("some string"));

        // different value – must be false
        DefineModel dm3 = new DefineModel();
        dm3.setName("myName");
        dm3.setValue("differentValue");
        assertFalse(dm1.equals(dm3));

        // different name – must be false
        DefineModel dm4 = new DefineModel();
        dm4.setName("differentName");
        dm4.setValue("myValue");
        assertFalse(dm1.equals(dm4));

        // both name and value differ – must be false
        DefineModel dm5 = new DefineModel();
        dm5.setName("otherName");
        dm5.setValue("otherValue");
        assertFalse(dm1.equals(dm5));
    }
}
