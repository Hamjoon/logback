package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link IfModel#hashCode()}.
 */
public class IfModel_hashCode_10_SBTest {

    @Test
    public void testHashCode() {
        // two identical objects must have the same hash code
        IfModel modelA = new IfModel();
        modelA.setCondition("condition-1");
        modelA.setBranchState("branch-1");

        IfModel modelB = new IfModel();
        modelB.setCondition("condition-1");
        modelB.setBranchState("branch-1");

        assertEquals("Identical objects should have identical hash codes", modelA.hashCode(), modelB.hashCode());

        // hash code must be stable across multiple invocations
        int firstHash = modelA.hashCode();
        int secondHash = modelA.hashCode();
        assertEquals("hashCode should be stable", firstHash, secondHash);

        // changing the condition must change the hash code
        IfModel modelC = new IfModel();
        modelC.setCondition("different-condition");
        modelC.setBranchState("branch-1");

        assertThat("Different condition should produce a different hash code",
                modelA.hashCode(), Matchers.not(modelC.hashCode()));

        // changing the branchState must also change the hash code
        IfModel modelD = new IfModel();
        modelD.setCondition("condition-1");
        modelD.setBranchState("different-branch");

        assertThat("Different branchState should produce a different hash code",
                modelA.hashCode(), Matchers.not(modelD.hashCode()));
    }
}
