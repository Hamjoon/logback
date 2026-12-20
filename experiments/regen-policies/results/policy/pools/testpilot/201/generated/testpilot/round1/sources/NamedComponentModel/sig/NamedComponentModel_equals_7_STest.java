package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_equals_7_STest {

    @Test
    public void testEquals() {
        // same instance
        NamedComponentModel self = new NamedComponentModel();
        self.setName("alpha");
        assertTrue("Object should be equal to itself", self.equals(self));

        // equal objects (same name)
        NamedComponentModel a = new NamedComponentModel();
        a.setName("beta");
        NamedComponentModel b = new NamedComponentModel();
        b.setName("beta");
        assertTrue("Objects with identical names should be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // different names
        NamedComponentModel c = new NamedComponentModel();
        c.setName("gamma");
        assertFalse("Objects with different names should not be equal", a.equals(c));

        // null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // different class comparison
        assertFalse("Object should not be equal to an instance of another class", a.equals("some string"));

        // both names null
        NamedComponentModel d = new NamedComponentModel();
        d.setName(null);
        NamedComponentModel e = new NamedComponentModel();
        e.setName(null);
        assertTrue("Objects with both names null should be equal", d.equals(e));
        assertTrue("Symmetry with null names", e.equals(d));

        // one name null, the other non‑null
        NamedComponentModel f = new NamedComponentModel();
        f.setName(null);
        NamedComponentModel g = new NamedComponentModel();
        g.setName("delta");
        assertFalse("Objects where only one name is null should not be equal", f.equals(g));
        assertFalse("Symmetry when only one name is null", g.equals(f));
    }
}
