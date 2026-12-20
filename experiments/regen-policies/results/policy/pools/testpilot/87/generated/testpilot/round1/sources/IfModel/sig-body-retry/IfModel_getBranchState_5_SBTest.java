package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IfModel_getBranchState_5_SBTest {

    @Test
    public void testGetBranchState() throws Exception {
        // Create an instance of IfModel
        IfModel ifModel = new IfModel();

        // By default the branchState should be null
        assertNull("Default branchState should be null", ifModel.getBranchState());

        // Use reflection to set the private branchState field
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Obtain any enum constant of BranchState (the actual name may vary across versions)
        Class<?> branchStateEnum = branchStateField.getType();
        Object anyBranchState = branchStateEnum.getEnumConstants()[0];
        branchStateField.set(ifModel, anyBranchState);

        // Verify that the getter returns the value we set
        assertEquals(anyBranchState, ifModel.getBranchState());
    }
}
