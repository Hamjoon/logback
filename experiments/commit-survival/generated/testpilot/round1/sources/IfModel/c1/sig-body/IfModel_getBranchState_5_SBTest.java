package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModel_getBranchState_5_SBTest {

    @Test
    public void testGetBranchState() {
        // Create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Verify the default state is null (or whatever the default is)
        // If the default is defined differently, adjust the expectation accordingly.
        assertThat(ifModel.getBranchState(), is(nullValue()));

        // Set the branch state to a known value
        ifModel.setBranchState(IfModel.BranchState.THEN);

        // Verify that getBranchState returns the value that was set
        assertThat(ifModel.getBranchState(), is(IfModel.BranchState.THEN));

        // Change the branch state to another value and verify again
        ifModel.setBranchState(IfModel.BranchState.ELSE);
        assertThat(ifModel.getBranchState(), is(IfModel.BranchState.ELSE));
    }
}
