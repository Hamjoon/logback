package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_equals_11_SBTest {

    @Test
    public void testEquals() {
        // create first instance
        IfModel a = new IfModel();
        a.setCondition("condition-1");

        // create second instance with identical state
        IfModel b = new IfModel();
        b.setCondition("condition-1");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric and logical equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // change condition – should break equality
        b.setCondition("different-condition");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // restore condition
        b.setCondition("condition-1");
        // (branchState handling removed because the enum constants are not available in this version)

        // compare with null – must be false
        assertFalse(a.equals(null));

        // compare with different class – must be false
        Model otherModel = new Model() {};
        assertFalse(a.equals(otherModel));
    }
}
