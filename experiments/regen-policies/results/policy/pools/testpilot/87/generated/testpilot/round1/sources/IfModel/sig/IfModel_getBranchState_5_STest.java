package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link IfModel#getBranchState()}.
 */
public class IfModel_getBranchState_5_STest {

    @Test
    public void testGetBranchState() {
        // Create a fresh IfModel instance.
        IfModel ifModel = new IfModel();

        // The freshly created model has not been evaluated yet,
        // therefore the branch state should be {@code null}.
        assertThat("Branch state should be null before any evaluation",
                ifModel.getBranchState(), Matchers.nullValue());

        // ------------------------------------------------------------
        // Simulate a state change.  The field that backs the getter is
        // private, so we use reflection to set it to a known value.
        // ------------------------------------------------------------
        try {
            java.lang.reflect.Field branchStateField =
                    IfModel.class.getDeclaredField("branchState");
            branchStateField.setAccessible(true);
            branchStateField.set(ifModel, IfModel.BranchState.THEN);
        } catch (Exception e) {
            fail("Unable to set branchState via reflection: " + e);
        }

        // After the reflective change the getter must return the value we set.
        assertEquals("Branch state should reflect the value set via reflection",
                IfModel.BranchState.THEN, ifModel.getBranchState());
    }
}
