package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class IfModel_equals_11_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create two instances
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        // access private fields via reflection
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // obtain two distinct enum constants (if possible)
        IfModel.BranchState[] states = IfModel.BranchState.values();
        assertTrue("IfModel must declare at least one BranchState constant", states.length > 0);
        IfModel.BranchState state1 = states[0];
        IfModel.BranchState state2 = states.length > 1 ? states[1] : state1; // fallback to same if only one

        // set identical values on both objects
        conditionField.set(a, "myCondition");
        branchStateField.set(a, state1);
        conditionField.set(b, "myCondition");
        branchStateField.set(b, state1);

        // reflexive
        assertTrue("object should be equal to itself", a.equals(a));

        // symmetric and same values
        assertTrue("objects with same fields should be equal", a.equals(b));
        assertTrue("symmetry of equals", b.equals(a));

        // null comparison
        assertFalse("object should not be equal to null", a.equals(null));

        // different class comparison
        assertFalse("object should not be equal to an instance of another class", a.equals("someString"));

        // different condition
        conditionField.set(b, "differentCondition");
        assertFalse("objects with different condition should not be equal", a.equals(b));

        // restore condition, change branchState (if a different value exists)
        conditionField.set(b, "myCondition");
        if (!state1.equals(state2)) {
            branchStateField.set(b, state2);
            assertFalse("objects with different branchState should not be equal", a.equals(b));
        }

        // finally, make them equal again
        branchStateField.set(b, state1);
        assertTrue("objects should be equal after restoring identical fields", a.equals(b));
    }
}
