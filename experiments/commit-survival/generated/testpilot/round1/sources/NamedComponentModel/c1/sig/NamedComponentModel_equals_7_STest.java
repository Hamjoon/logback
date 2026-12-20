package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_equals_7_STest {

    @Test
    public void testEquals() {
        // Reflexive
        NamedComponentModel a = new NamedComponentModel();
        a.setName("componentA");
        assertTrue("Object should be equal to itself", a.equals(a));

        // Symmetric & same logical state (same name)
        NamedComponentModel b = new NamedComponentModel();
        b.setName("componentA");
        assertTrue("Objects with same name should be equal (a.equals(b))", a.equals(b));
        assertTrue("Objects with same name should be equal (b.equals(a))", b.equals(a));

        // Null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // Different class comparison
        assertFalse("Object should not be equal to an instance of another class", a.equals("some string"));

        // Different name
        NamedComponentModel c = new NamedComponentModel();
        c.setName("differentName");
        assertFalse("Objects with different names should not be equal", a.equals(c));

        // Both names null (default state) – should be equal if the implementation treats nulls as equal
        NamedComponentModel d = new NamedComponentModel(); // name defaults to null
        NamedComponentModel e = new NamedComponentModel(); // name defaults to null
        assertTrue("Objects with both names null should be equal", d.equals(e));
    }
}
