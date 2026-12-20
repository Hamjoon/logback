package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;

import static org.junit.Assert.*;

public class IfModel_equals_11_SBTest {

    @Test
    public void testEquals() {
        // obtain the enum constants without relying on their names
        BranchState[] states = BranchState.values();
        assertTrue("BranchState enum must contain at least two values for the test", states.length >= 2);
        BranchState thenState = states[0];
        BranchState elseState = states[1];

        // two identical models – should be equal
        IfModel modelA = new IfModel();
        modelA.setBranchState(thenState);
        modelA.setCondition("condition-1");

        IfModel modelB = new IfModel();
        modelB.setBranchState(thenState);
        modelB.setCondition("condition-1");

        assertTrue("Identical models must be equal", modelA.equals(modelB));
        assertTrue("Equality must be symmetric", modelB.equals(modelA));

        // same class but different branchState – must not be equal
        IfModel modelDiffBranch = new IfModel();
        modelDiffBranch.setBranchState(elseState);
        modelDiffBranch.setCondition("condition-1");
        assertFalse("Different branchState must break equality", modelA.equals(modelDiffBranch));

        // same class but different condition – must not be equal
        IfModel modelDiffCondition = new IfModel();
        modelDiffCondition.setBranchState(thenState);
        modelDiffCondition.setCondition("different-condition");
        assertFalse("Different condition must break equality", modelA.equals(modelDiffCondition));

        // compare with null – must be false
        assertFalse("Model must not be equal to null", modelA.equals(null));

        // compare with an unrelated type – must be false
        assertFalse("Model must not be equal to an object of another class", modelA.equals("some string"));
    }
}
