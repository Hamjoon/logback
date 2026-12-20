package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_equals_6_STest {

    @Test
    public void testEquals() {
        // same instance
        NamedModel self = new NamedModel();
        self.setName("alpha");
        assertTrue("Object should be equal to itself", self.equals(self));

        // equal objects (same name)
        NamedModel a = new NamedModel();
        a.setName("beta");
        NamedModel b = new NamedModel();
        b.setName("beta");
        assertTrue("Objects with identical names should be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // different names
        NamedModel c = new NamedModel();
        c.setName("gamma");
        assertFalse("Objects with different names must not be equal", a.equals(c));

        // null comparison
        assertFalse("Object must not be equal to null", a.equals(null));

        // different class
        Object other = new Object();
        assertFalse("Object must not be equal to an instance of another class", a.equals(other));

        // both names null (if the implementation allows it)
        NamedModel d = new NamedModel(); // name stays null
        NamedModel e = new NamedModel(); // name stays null
        assertTrue("Both names null should be considered equal", d.equals(e));
    }
}
