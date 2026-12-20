package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_equals_7_SBTest {

    @Test
    public void testEquals() {
        // Reflexive
        NamedComponentModel a = new NamedComponentModel();
        a.setName("foo");
        assertTrue(a.equals(a));

        // Null comparison
        assertFalse(a.equals(null));

        // Different class comparison
        assertFalse(a.equals("some string"));

        // Symmetric equality with same name
        NamedComponentModel b = new NamedComponentModel();
        b.setName("foo");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Inequality with different name
        NamedComponentModel c = new NamedComponentModel();
        c.setName("bar");
        assertFalse(a.equals(c));

        // Equality when both names are null
        NamedComponentModel d = new NamedComponentModel();
        d.setName(null);
        NamedComponentModel e = new NamedComponentModel();
        e.setName(null);
        assertTrue(d.equals(e));

        // Inequality when one name is null and the other is not
        assertFalse(d.equals(a));
    }
}
