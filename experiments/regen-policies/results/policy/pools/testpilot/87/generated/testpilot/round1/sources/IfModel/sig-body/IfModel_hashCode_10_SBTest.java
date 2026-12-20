package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#hashCode()}.
 */
public class IfModel_hashCode_10_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // create two instances
        IfModel modelA = new IfModel();
        IfModel modelB = new IfModel();

        // obtain the private fields that participate in hashCode computation
        Field branchField = IfModel.class.getDeclaredField("branchState");
        branchField.setAccessible(true);
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);

        // set identical values for both instances
        // BranchState is an enum in the same package – use reflection to avoid a direct compile‑time dependency
        Object ifState = Enum.valueOf(
                (Class<Enum>) Class.forName("ch.qos.logback.core.model.conditional.BranchState"),
                "IF");
        branchField.set(modelA, ifState);
        branchField.set(modelB, ifState);

        // Condition is an interface/class in the same package – create a mock of it
        Class<?> conditionClass = Class.forName("ch.qos.logback.core.model.conditional.Condition");
        Object conditionMock = Mockito.mock(conditionClass);
        conditionField.set(modelA, conditionMock);
        conditionField.set(modelB, conditionMock);

        // hashCode must be identical for objects with identical state
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        assertEquals("Hash codes should be equal for identical state", hashA, hashB);

        // modify the branchState of modelB and verify that the hash code changes
        Object elseState = Enum.valueOf(
                (Class<Enum>) Class.forName("ch.qos.logback.core.model.conditional.BranchState"),
                "ELSE");
        branchField.set(modelB, elseState);
        int hashBModified = modelB.hashCode();
        assertThat("Hash code should change when branchState changes",
                hashBModified, Matchers.not(Matchers.equalTo(hashA)));
    }
}
