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
        // Simulate a state change. The field that backs the getter is
        // private, so we use reflection to set it to a known value.
        // ------------------------------------------------------------
        try {
            java.lang.reflect.Field branchStateField =
                    IfModel.class.getDeclaredField("branchState");
            branchStateField.setAccessible(true);

            // Obtain the enum class and pick its first constant (avoids
            // compile‑time dependency on the actual constant name).
            Class<?> enumClass = IfModel.BranchState.class;
            Object[] enumConstants = enumClass.getEnumConstants();
            assertTrue("BranchState enum should have at least one constant", enumConstants.length > 0);
            Object firstConstant = enumConstants[0];

            // Set the private field to the chosen enum constant.
            branchStateField.set(ifModel, firstConstant);

            // Verify that the getter returns exactly the value we set.
            assertEquals("Branch state should reflect the value set via reflection",
                    firstConstant, ifModel.getBranchState());
        } catch (Exception e) {
            fail("Unable to set branchState via reflection: " + e);
        }
    }
}
