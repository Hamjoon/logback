package ch.qos.logback.core.model.conditional;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class IfModel_setBranchState_6_SBTest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Obtain the (possibly non‑public) BranchState enum class via reflection
        Class<?> branchStateClass = Class.forName(
                "ch.qos.logback.core.model.conditional.IfModel$BranchState");

        // Get all enum constants (TRUE, FALSE, UNKNOWN, … whatever the implementation provides)
        Object[] branchStates = branchStateClass.getEnumConstants();
        assertTrue("BranchState enum should define at least one constant", branchStates.length > 0);

        // Locate the setBranchState method that accepts the enum type
        Method setBranchStateMethod = IfModel.class.getMethod("setBranchState", branchStateClass);
        setBranchStateMethod.setAccessible(true);

        // For each possible BranchState value, invoke the setter and verify the private field
        for (Object state : branchStates) {
            // Act: set the branch state
            setBranchStateMethod.invoke(ifModel, state);

            // Assert: the private field "branchState" now holds the same enum constant
            assertBranchState(ifModel, state);
        }
    }

    /**
     * Helper that uses reflection to read the private {@code branchState} field from {@link IfModel}
     * and asserts that it matches the expected enum constant.
     */
    private void assertBranchState(IfModel model, Object expected) throws Exception {
        Field field = IfModel.class.getDeclaredField("branchState");
        field.setAccessible(true);
        Object actual = field.get(model);
        assertEquals("branchState should be set to " + expected, expected, actual);
    }
}
