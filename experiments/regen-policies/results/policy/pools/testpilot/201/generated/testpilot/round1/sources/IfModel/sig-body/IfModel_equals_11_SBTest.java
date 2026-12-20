package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class IfModel_equals_11_SBTest {

    @Test
    public void testEquals() {
        // create two identical instances
        IfModel a = new IfModel();
        a.setCondition("condition");
        a.setBranchState(IfModel.BranchState.THEN);

        IfModel b = new IfModel();
        b.setCondition("condition");
        b.setBranchState(IfModel.BranchState.THEN);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric and logical equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // consistency with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals(new Object()));

        // different condition -> not equal
        b.setCondition("different");
        assertFalse(a.equals(b));

        // restore condition, change branchState -> not equal
        b.setCondition("condition");
        b.setBranchState(IfModel.BranchState.ELSE);
        assertFalse(a.equals(b));

        // ensure that after making them identical again they are equal
        b.setBranchState(IfModel.BranchState.THEN);
        assertTrue(a.equals(b));
    }
}
