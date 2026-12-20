package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.nullValue;

public class IfModel_resetBranchState_8_SBTest {

    @Test
    public void testResetBranchState() throws Exception {
        // Arrange: create an IfModel instance and force a non‑null branchState
        IfModel ifModel = new IfModel();

        // The field name used by IfModel to store the branch state is assumed to be "branchState".
        // Use reflection to set it to a dummy non‑null value.
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        branchStateField.set(ifModel, new Object());

        // Act: invoke the method under test
        ifModel.resetBranchState();

        // Assert: the branchState field should have been cleared (set to null)
        assertThat(branchStateField.get(ifModel), nullValue());
    }
}
